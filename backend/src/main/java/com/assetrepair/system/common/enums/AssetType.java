package com.assetrepair.system.common.enums;

import lombok.Getter;

@Getter
public enum AssetType {
    DESKTOP("PC"),      // 台式机
    LAPTOP("NB"),       // 笔记本
    MONITOR("MT"),      // 显示器
    KEYBOARD("KB"),     // 键盘
    MOUSE("MS");        // 鼠标

    private final String code;  // 用于资产编号前缀

    AssetType(String code) {
        this.code = code;
    }
}
