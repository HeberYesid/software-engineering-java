package co.edu.unbosque.resilience;

public class TokenBucketRateLimiter {
    private final long capacity;
    private final long tokensPerMs;   // tokens generados por milisegundo
    private final Object lock = new Object();

    private long availableTokens;
    private long lastRefillTime;

    public TokenBucketRateLimiter(long capacityPerSecond) {
        this.capacity = capacityPerSecond;
        this.tokensPerMs = Math.max(1, capacityPerSecond / 1000);
        this.availableTokens = capacityPerSecond;
        this.lastRefillTime = System.currentTimeMillis();
    }

    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    public boolean tryAcquire(long tokens) {
        synchronized (lock) {
            refill();
            if (availableTokens >= tokens) {
                availableTokens -= tokens;
                return true;
            }
            return false; // rate limit alcanzado
        }
    }

    private void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTime;
        availableTokens = Math.min(capacity,
                availableTokens + elapsed * tokensPerMs);
        lastRefillTime = now;
    }

    public long getAvailableTokens() {
        synchronized (lock) { refill(); return availableTokens; }
    }
}