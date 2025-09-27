package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import xyz.mlxkj.hamlogbook_server.common.Result;

@RestController
@RequestMapping("/application")
public class ApiController {

  @RequestMapping("/*")
  public Result logAllRequests(@RequestBody(required = false) String body, javax.servlet.http.HttpServletRequest request) {
    // 输出请求体
    System.out.println("Received request body: " + body);

    // 输出请求头
    java.util.Enumeration<String> headerNames = request.getHeaderNames();
    System.out.println("Request Headers:");
    while (headerNames.hasMoreElements()) {
      String headerName = headerNames.nextElement();
      String headerValue = request.getHeader(headerName);
      System.out.println(headerName + ": " + headerValue);
    }
    return Result.success(null);
  }
}
