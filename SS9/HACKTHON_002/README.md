Dưới đây là nội dung bạn có thể đưa thẳng vào file `.md`:

```md
# Phân tích lỗi JWT Authentication Filter và giải pháp xử lý tập trung

## 1. Nguyên nhân gốc rễ

Lỗi xảy ra trong `JwtAuthenticationFilter` tại dòng:

```java
String token = authHeader.substring(7);
```

Khi request không gửi header `Authorization`, giá trị `authHeader` sẽ là `null`.

Vì vậy, việc gọi:

```java
authHeader.substring(7)
```

sẽ gây ra lỗi:

```text
NullPointerException: Cannot invoke "String.substring(int)" because "authHeader" is null
```

Đây là lỗi lập trình/runtime exception, không phải lỗi xác thực được Spring Security xử lý đúng cách. Do đó server trả về `HTTP 500 Internal Server Error` thay vì `HTTP 401 Unauthorized`.

## 2. Vì sao không nên chỉ dùng try-catch trong Filter?

Có thể sửa nhanh bằng cách thêm `try-catch` trong `JwtAuthenticationFilter`, ví dụ:

```java
try {
    String authHeader = request.getHeader("Authorization");
    String token = authHeader.substring(7);

    String username = Jwts.parser()
            .setSigningKey(SECRET_KEY)
            .parseClaimsJws(token)
            .getBody()
            .getSubject();

} catch (Exception e) {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.getWriter().write("{\"error\":\"UNAUTHORIZED\"}");
}
```

Tuy nhiên cách này không nên dùng làm giải pháp chính vì:

1. Logic xử lý lỗi bị đặt trực tiếp trong Filter, làm Filter vừa xác thực token vừa tự định dạng response.
2. Nếu có nhiều filter hoặc nhiều loại lỗi xác thực khác nhau, mỗi nơi lại phải tự viết response JSON.
3. Format lỗi dễ bị không đồng nhất giữa các API.
4. Khó mở rộng khi muốn chuẩn hóa lỗi như `MISSING_TOKEN`, `INVALID_TOKEN`, `EXPIRED_TOKEN`.
5. Không tận dụng đúng cơ chế xử lý lỗi xác thực của Spring Security.

Filter chỉ nên làm nhiệm vụ đọc token, kiểm tra token và thiết lập Authentication vào SecurityContext. Việc trả response lỗi nên được xử lý tập trung bởi `AuthenticationEntryPoint`.

## 3. Giải pháp đúng: dùng AuthenticationEntryPoint

Spring Security cung cấp `AuthenticationEntryPoint` để xử lý tập trung các lỗi xác thực.

Khi request chưa được xác thực hoặc token không hợp lệ, hệ thống sẽ gọi `AuthenticationEntryPoint` để trả về response chuẩn.

Ví dụ:

```java
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        Map<String, String> body = Map.of(
                "error", "UNAUTHORIZED",
                "message", authException.getMessage()
        );

        objectMapper.writeValue(response.getWriter(), body);
    }
}
```

## 4. Sửa JwtAuthenticationFilter

Filter cần kiểm tra header trước khi gọi `substring`.

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthenticationEntryPoint authenticationEntryPoint;

    public JwtAuthenticationFilter(AuthenticationEntryPoint authenticationEntryPoint) {
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            authenticationEntryPoint.commence(
                    request,
                    response,
                    new AuthenticationCredentialsNotFoundException(
                            "Missing or invalid Authorization token"
                    )
            );
            return;
        }

        try {
            String token = authHeader.substring(BEARER_PREFIX.length());

            String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            if (username != null
                    && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Tao Authentication va set vao SecurityContext
            }

            filterChain.doFilter(request, response);

        } catch (JwtException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();

            authenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Invalid JWT token", ex)
            );
        }
    }
}
```

## 5. Cấu hình SecurityConfig

Cần đăng ký `AuthenticationEntryPoint` trong Spring Security:

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }
}
```

## 6. Kết quả sau khi sửa

Khi request thiếu token:

```http
GET /api/users
Authorization: <không có>
```

Server trả về:

```http
HTTP/1.1 401 Unauthorized
Content-Type: application/json
```

Body:

```json
{
  "error": "UNAUTHORIZED",
  "message": "Missing or invalid Authorization token"
}
```

Khi token sai hoặc hết hạn:

```json
{
  "error": "UNAUTHORIZED",
  "message": "Invalid JWT token"
}
```

## 7. Kết luận

Lỗi `NullPointerException` xảy ra vì filter xử lý token mà không kiểm tra header `Authorization`.

Không nên chỉ dùng `try-catch` đơn thuần trong filter vì cách đó làm phân tán logic xử lý lỗi, khó chuẩn hóa response và không tận dụng đúng cơ chế của Spring Security.

Giải pháp tốt hơn là:

- Kiểm tra token cẩn thận trong `JwtAuthenticationFilter`.
- Chuyển lỗi xác thực về `AuthenticationEntryPoint`.
- Cấu hình `AuthenticationEntryPoint` trong `SecurityConfig`.
- Trả về JSON lỗi thống nhất với HTTP status `401 Unauthorized`.

Cách này giúp hệ thống ổn định hơn, tránh lỗi `500 Internal Server Error` và đảm bảo mọi lỗi xác thực đều có format JSON đồng nhất.
```