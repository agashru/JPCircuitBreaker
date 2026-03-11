package org.example;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.IntFunction;

/*
*
# Overview

Implement a Circuit Breaker pattern to prevent cascading failures when calling external services.
The circuit breaker counts failures and stops calling a failing service after a threshold is reached.

## Requirements

Implement a circuit breaker with two states:

- Passing (default): Function calls pass through normally
- Blocking: Function calls are blocked, returning immediate errors

## Functionality:

- Accept a function to protect and a failure threshold
- Track consecutive failures
- When passing: Execute the function and return its result
- When failures reach threshold: Switch to blocking state
- When blocking: Return errors without calling the function

## Basic Usage Example:

``` pseudo
val circuitBreaker = CircuitBreaker(callExternalService, failureThreshold = 3)
val result = circuitBreaker.execute(parameters)
```
 */

public class CircuitBreaker<T, R> {
    CircuitBreakerConfig conifg;
    Function<T, R> functionCall;
    AtomicInteger consecutiveFailures = new AtomicInteger(0);
    AtomicReference<State> state = new AtomicReference<>(State.CLOSED);

    public CircuitBreaker(CircuitBreakerConfig config,Function<T, R> functionCall ){
        this.conifg = config;
        this.functionCall = functionCall;
    }

    public R execute (T parameters){
        if(allowRequest()) {
            try {
                R result = functionCall.apply(parameters);
                onSucess();
                return  result;
            }catch (Exception ex){
                onFailure();
                return null;
            }
        }
        return  null;
    }

    public void onSucess(){
        consecutiveFailures.set(0);
    }

    public void onFailure(){
        if(state.get() == State.CLOSED){
            int failureCount = consecutiveFailures.incrementAndGet();
            if(failureCount >= conifg.getFailureThreshold()){
                state.set(State.OPEN);
            }
        }
    }

    public  boolean allowRequest(){
        return state.get() == State.CLOSED ;
    }

    public  static  void main (String[] args){
        CircuitBreakerConfig config = new CircuitBreakerConfig(1);
        Function<String, String> functionCall = (String s) -> {
            throw new RuntimeException("Exception");
        };
        CircuitBreaker<String, String> cb = new CircuitBreaker<>(config, functionCall);
        String result = cb.execute("Code");
        System.out.println(result);
    }

}
