package ru.bsuedu.cad.lab;

import java.util.Locale;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ParsingTimingAspect {
    @Around("execution(* ru.bsuedu.cad.lab.CSVParser.parse(java.lang.String))")
    public Object measureParsing(ProceedingJoinPoint invocation) throws Throwable {
        long start = System.nanoTime();
        try {
            return invocation.proceed();
        } finally {
            double milliseconds = (System.nanoTime() - start) / 1_000_000.0;
            System.out.printf(Locale.ROOT, "CSVParser.parse: %.3f мс%n", milliseconds);
        }
    }
}
