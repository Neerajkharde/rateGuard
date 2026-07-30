redis.call('ZREMRANGEBYSCORE', KEYS[1], 0, ARGV[1] - ARGV[2])

local count = redis.call('ZCARD', KEYS[1])

if count >= tonumber(ARGV[3]) then
    return 0
end

redis.call('ZADD', KEYS[1], ARGV[1], ARGV[4])

redis.call('EXPIRE', KEYS[1], ARGV[2])

return 1