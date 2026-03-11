package org.example;

public class CircuitBreakerConfig {
    public int getFailureThreshold() {
        return failureThreshold;
    }

    private    final int failureThreshold ;

    public CircuitBreakerConfig(int failureThreshold){
        this.failureThreshold = failureThreshold;
    }


}
