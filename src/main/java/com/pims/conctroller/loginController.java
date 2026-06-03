package com.pims.conctroller;


import com.pims.entity.sysuser;
import com.pims.mapper.sysuserMapper;
import com.pims.service.loginservice;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class loginController {
    @Resource
    private loginservice loginservice;
    @Resource
    private sysuserMapper sysusermapper;

    @GetMapping("/")
    public String loginPage(){return "login";}

    @PostMapping("/login")
    public String login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            Model model) {
        sysuser user = sysusermapper.selectUser(username, password);
        Integer role = null;
        if(user != null){
            role = user.getRoleType();
        }
        String temp_role = loginservice.loginverify(username, password, role);
        if(temp_role == null){
            model.addAttribute("msg","账号或密码错误");
            return "login";
        }
        switch (temp_role) {
            case "admin":
                return "index";
            case "Receptionist":
                return "index";
            case "Doctor":
                return "index";
            case "Pharmacis":
                return "index";
            case "Finance":
                return "index";
            default:
                return "login";
        }
    }
}
