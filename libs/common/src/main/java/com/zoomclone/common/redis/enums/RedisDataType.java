package com.zoomclone.common.redis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.convert.RedisData;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum RedisDataType {
    STRING("String", "Stores a single key-value pair"),
    HASH("Hash", "Stores field-value pairs in a hash"),
    ZSET("Sorted Set", "Stores unique members sorted by score"),
    SET("Set", "Stores unique unordered members"),
    PUB_SUB("Pub/Sub", "Publish/Subscribe messaging channel");

    private final String typeName;
    private final String description;
}
