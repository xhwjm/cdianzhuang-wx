package com.charging.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.User;
import com.charging.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 用户管理")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "用户列表")
    @GetMapping("/list")
    public R<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<User> p = userService.lambdaQuery()
                .like(keyword != null, User::getNickname, keyword)
                .or()
                .like(keyword != null, User::getPhone, keyword)
                .orderByDesc(User::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }

    @Operation(summary = "禁用/启用用户")
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> params) {
        Integer status = params.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return R.error("状态值不合法，只能为0或1");
        }
        User user = userService.getById(id);
        if (user == null) {
            return R.error("用户不存在");
        }
        user.setStatus(status);
        userService.updateById(user);
        return R.ok();
    }
}
