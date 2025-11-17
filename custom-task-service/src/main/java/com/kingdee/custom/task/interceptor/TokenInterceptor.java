// package com.kingdee.custom.task.interceptor;

// import lombok.extern.slf4j.XSlf4j;
// import org.apache.commons.lang.StringUtils;
// import org.springframework.web.servlet.HandlerInterceptor;

// import javax.servlet.http.HttpServletRequest;
// import javax.servlet.http.HttpServletResponse;
// import java.io.IOException;
// import java.util.HashMap;
// import java.util.Map;

// import static com.kingdee.custom.task.util.Md5Util.getAiCaseGeneMD5;
// import static com.sun.activation.registries.LogSupport.log;


// @XSlf4j
// public class TokenInterceptor implements HandlerInterceptor {

//     @Override
//     public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {

//         String signature=request.getHeader("signature");
//         Map<String, String[]> headers=request.getParameterMap();
//         if(StringUtils.isNotBlank(signature)&&headers!=null){
//             if(!headers.isEmpty()){
//                 Map<String, String> params=new HashMap<>();
//                 for(Map.Entry<String, String[]> entry:headers.entrySet()){
//                     params.put(entry.getKey(),entry.getValue()[0]);
//                 }
//                 // 实现token验证的逻辑
//                 boolean isTokenValid = validateToken(signature,params);
//                 log("当前请求鉴权结果:"+isTokenValid);
//                 if (!isTokenValid) {
//                     setResponseInfo(response);
//                     return false; // 如果token无效，则不继续执行请求
//                 }else{
//                     return true;
//                 }
//             }else{
//                 setResponseInfo(response);
//                 return false;
//             }
//         }else{
//             setResponseInfo(response);
//             return false;
//         }

//     }

//     private boolean validateToken(String signature, Map<String, String> params) {
//         // 返回true或false表示验签是否通过
//         String validateStr= getAiCaseGeneMD5(params);
//         return signature.equals(validateStr);
//     }

//     private void setResponseInfo(HttpServletResponse response) throws IOException {
//         response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//         response.setContentType("application/json");
//         response.setCharacterEncoding("UTF-8");
//         response.getWriter().write("{\"errorCode\": \"401\",\"success\": \"false\",\"error\": \"非法请求,鉴权未通过\"}");
//     }

// }
