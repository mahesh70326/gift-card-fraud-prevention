package com.bc0409.giftcard;
import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;import java.util.concurrent.*;
@Component public class RequestThrottle extends OncePerRequestFilter {
 private record Window(long start,int count){} private final ConcurrentHashMap<String,Window> windows=new ConcurrentHashMap<>();
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException {
  String path=req.getRequestURI();if(!path.equals("/api/cards/balance")&&!path.equals("/api/cards/redeem")){chain.doFilter(req,res);return;}
  long now=System.currentTimeMillis();String key=req.getRemoteAddr();Window w=windows.compute(key,(k,old)->old==null||now-old.start()>60000?new Window(now,1):new Window(old.start(),old.count()+1));
  if(w.count()>60){res.setStatus(429);res.setContentType("application/json");res.getWriter().write("{\"error\":\"Too many requests\"}");return;}chain.doFilter(req,res);
 }
}
