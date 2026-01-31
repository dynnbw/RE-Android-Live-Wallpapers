package com.samsung.android.livewallpaper.luminousdots.classes;

import java.util.Map;

public class RandomPatternAttr {
    public int alphaLv;
    public int amount;
    public int arrIdx;
    public int colorIdx;
    public boolean isReverse;
    public ConstGraphic mConst;
    public int objCnt;
    public int patternIdx;
    public Map<Integer, RandomModel> randomPatternList;
    public int shapeIdx;
    public float speed;
    public int colorTheme = 0;
    public long eventEndTime = 0;
    public int offsetX = 0;
    public int offsetY = 0;
    public int startTime = 0;
    public int endTime = 0;
    public int minusSpeed = 0;
    public int nextTime = 0;

    public RandomPatternAttr(int i, Map<Integer, RandomModel> map, ConstGraphic constGraphic, int i2, int i3, int i4, int i5, int i6, int i7, float f) {
        this.shapeIdx = 0;
        this.arrIdx = 0;
        this.speed = 0.0f;
        this.objCnt = 0;
        this.patternIdx = 0;
        this.colorIdx = 0;
        this.amount = 5;
        this.arrIdx = i;
        this.randomPatternList = map;
        this.mConst = constGraphic;
        this.objCnt = i2;
        this.alphaLv = i3;
        this.patternIdx = i4;
        this.colorIdx = i5;
        this.shapeIdx = i6;
        this.amount = i7;
        this.speed = f;
    }
}