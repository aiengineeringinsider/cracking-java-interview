-- KEYS[1]: the bucket   ARGV: its size, and the new tokens in one second
-- Returns 0 if the request may go, or the milliseconds until the next token
local size, speed = tonumber(ARGV[1]), tonumber(ARGV[2])
local time = redis.call('TIME')                              -- One clock for all gateways
local now = tonumber(time[1]) + tonumber(time[2]) / 1000000
local bucket = redis.call('HMGET', KEYS[1], 'tokens', 'time')
local tokens = tonumber(bucket[1]) or size                   -- A new bucket is full
local before = tonumber(bucket[2]) or now

tokens = math.min(size, tokens + (now - before) * speed)
local wait = 0
if tokens >= 1 then tokens = tokens - 1
else wait = math.ceil((1 - tokens) / speed * 1000) end

redis.call('HSET', KEYS[1], 'tokens', tokens, 'time', string.format('%.6f', now))
redis.call('PEXPIRE', KEYS[1], math.ceil(size / speed * 1000))   -- A full bucket can go away
return wait
