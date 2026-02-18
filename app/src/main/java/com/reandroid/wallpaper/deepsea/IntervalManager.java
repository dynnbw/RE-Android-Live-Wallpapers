package com.reandroid.wallpaper.deepsea;

import java.util.ArrayList;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class IntervalManager {
    private final float MOVE_X = -4.5f;
    private final float MOVE_Y = -8.1f;
    private final float INTERVAL = 1.8f;
    private final float MARGIN = 0.1f;
    private float mIntervalX = 1.8f;
    private float mIntervalY = 1.8f;
    private float mMarginX = 0.1f;
    private float mMarginY = 0.1f;
    private float mMoveX = -4.5f;
    private float mMoveY = -8.1f;
    private final int mDevideX = 5;
    private final int mDevideY = 9;
    private ArrayList<IntervalVO> mList = null;
    private ArrayList<IntervalVO> mNotOccupiedList = null;

    IntervalManager() {
    }

    public void initList() {
        this.mList = new ArrayList<>();
        for (int i = 0; i < 45; i++) {
            float f = this.mIntervalX;
            float f2 = this.mMoveX;
            float f3 = this.mIntervalY;
            float f4 = this.mMoveY;
            IntervalVO intervalVO = new IntervalVO();
            intervalVO.setID(i);
            intervalVO.setMinX(((i % 5) * f) + f2 + this.mMarginX);
            intervalVO.setMaxX(((((i % 5) + 1) * f) + f2) - this.mMarginX);
            intervalVO.setMinY(this.mMarginY + ((i % 9) * f3) + f4);
            intervalVO.setMaxY(this.mMarginY + (((i % 9) + 1) * f3) + f4);
            this.mList.add(intervalVO);
        }
    }

    public void setIsOccupiedToFalseByIndex(int i) {
        IntervalVO intervalVO = this.mList.get(i);
        intervalVO.setIsOccupied(false);
        if (this.mNotOccupiedList == null) {
            this.mNotOccupiedList = new ArrayList<>();
        }
        this.mNotOccupiedList.add(intervalVO);
    }

    public void setNotOccupiedList() {
        int size = this.mList.size();
        this.mNotOccupiedList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            IntervalVO intervalVO = this.mList.get(i);
            if (!intervalVO.isOccupied()) {
                this.mNotOccupiedList.add(intervalVO);
            }
        }
    }

    public IntervalVO getNotOccupiedVO() {
        ArrayList<IntervalVO> arrayList = this.mNotOccupiedList;
        if (arrayList == null || arrayList.isEmpty()) {
            return null;
        }
        double random = Math.random();
        double size = this.mNotOccupiedList.size();
        Double.isNaN(size);
        int i = (int) (random * size);
        IntervalVO intervalVO = this.mNotOccupiedList.get(i);
        this.mNotOccupiedList.remove(i);
        return intervalVO;
    }

    public IntervalVO getNotOccupiedVOByZUp() {
        ArrayList<IntervalVO> arrayList = this.mNotOccupiedList;
        IntervalVO intervalVO = null;
        if (arrayList == null || arrayList.isEmpty()) {
            return null;
        }
        int size = this.mNotOccupiedList.size();
        int i = 0;
        while (true) {
            if (i < size) {
                IntervalVO intervalVO2 = this.mNotOccupiedList.get(i);
                int id = intervalVO2.getID();
                int i2 = id % 9;
                if (id % 5 == 2 && i2 >= 3 && i2 <= 5) {
                    this.mNotOccupiedList.remove(i);
                    intervalVO = intervalVO2;
                    break;
                }
                i++;
            } else {
                break;
            }
        }
        return intervalVO == null ? getNotOccupiedVO() : intervalVO;
    }

    public IntervalVO getNotOccupiedVOByZDown() {
        ArrayList<IntervalVO> arrayList = this.mNotOccupiedList;
        if (arrayList == null || arrayList.isEmpty()) {
            return null;
        }
        int size = this.mNotOccupiedList.size();
        for (int i = 0; i < size; i++) {
            int id = this.mNotOccupiedList.get(i).getID();
            int i2 = id % 9;
            if (id % 5 != 2 || i2 < 3 || i2 > 5) {
                this.mNotOccupiedList.remove(i);
                break;
            }
        }
        return getNotOccupiedVO();
    }

    public void changeMove(int i, int i2) {
        if (i > 720 || i2 > 1280) {
            float f = (i / 720.0f) * 2.0f;
            this.mMoveX = (-4.5f) * f;
            this.mIntervalX = f * 1.8f;
            this.mMarginX = f * 0.1f;
            float f2 = (i2 / 1280.0f) * 2.0f;
            this.mMoveY = (-8.1f) * f2;
            this.mIntervalY = 1.8f * f2;
            this.mMarginY = f2 * 0.1f;
            return;
        }
        this.mMoveX = -4.5f;
        this.mIntervalX = 1.8f;
        this.mMarginX = 0.1f;
        this.mMoveY = -8.1f;
        this.mIntervalY = 1.8f;
        this.mMarginY = 0.1f;
    }
}
