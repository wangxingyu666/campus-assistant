package top.wxy.assistant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.wxy.assistant.config.Result;
import top.wxy.assistant.dto.LoginDTO;
import top.wxy.assistant.dto.RegisterDTO;
import top.wxy.assistant.service.AuthService;
import top.wxy.assistant.utils.JwtUtil;
import top.wxy.assistant.vo.LoginResponse;
import top.wxy.assistant.vo.UserVO;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     *
     * @param loginDTO 登录DTO
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            LoginResponse response = authService.login(loginDTO);
            return Result.success(response);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    /**
     * 用户注册
     *
     * @param registerDTO 注册DTO
     * @return 注册响应（自动登录）
     */
    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterDTO registerDTO) {
        try {
            LoginResponse response = authService.register(registerDTO);
            return Result.success(response);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     *
     * @param token JWT Token（从Header获取）
     * @return 用户信息
     */
    @GetMapping("/user/info")
    public Result<UserVO> getUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            // 从Header中提取Token（格式：Bearer {token}）
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error(401, "未授权，请先登录");
            }

            String jwtToken = token.substring(7);
            if (!jwtUtil.validateToken(jwtToken)) {
                return Result.error(401, "Token已过期，请重新登录");
            }

            Long userId = jwtUtil.getUserIdFromToken(jwtToken);
            UserVO userInfo = authService.getUserInfo(userId);
            return Result.success(userInfo);
        } catch (Exception e) {
            return Result.error(401, "Token无效");
        }
    }
}

