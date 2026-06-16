package com.nexstudy.model;

import java.util.Map;

public final class ModuleParser {
    private ModuleParser() {
    }

    public static Module fromMap(Map<String, Object> item) {
        String id = String.valueOf(item.get("id"));
        String name = String.valueOf(item.get("name"));
        Object subtitleObj = item.get("subtitle");
        Object tagObj = item.get("tag");
        String subtitle = subtitleObj == null ? "" : String.valueOf(subtitleObj);
        String tag = tagObj == null ? "" : String.valueOf(tagObj);
        float grade = Float.parseFloat(String.valueOf(item.get("grade")));
        int progress = (int) Double.parseDouble(String.valueOf(item.get("progressPercent")));
        return new Module(id, name, subtitle, tag, grade, progress);
    }
}
