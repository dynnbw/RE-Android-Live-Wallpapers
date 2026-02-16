package com.reandroid.wallpaper.luminousdots.utils;

import com.reandroid.wallpaper.luminousdots.classes.Const;
import com.reandroid.wallpaper.luminousdots.classes.RandomModel;
import com.reandroid.wallpaper.luminousdots.classes.RandomPatternAttr;

public class RandomPatternThread extends Thread {
    public long SystemTimer;
    private RandomPatternAttr attr;
    public boolean isRunning = true;

    public RandomPatternThread(RandomPatternAttr randomPatternAttr) {
        this.attr = randomPatternAttr;
    }

    @Override
    public void run() {
        int[][] randomObjShape = this.attr.mConst.getRandomObjShape(this.attr.patternIdx);
        RandomModel randomModel = new RandomModel(this.attr.mConst, randomObjShape.length - 1, randomObjShape[1].length);
        int i = this.attr.colorIdx;
        int i2 = this.attr.alphaLv;
        int i3 = this.attr.patternIdx;
        int i4 = this.attr.startTime;
        int i5 = this.attr.endTime;
        int i6 = ((int) Const.diagonalXY) / 32;
        int i7 = i6 * 16;
        int i8 = 0;
        randomModel.eventStartTime = this.attr.startTime + this.attr.nextTime;
        RandomPatternAttr randomPatternAttr = this.attr;
        int i9 = (this.attr.startTime * 2) + (randomObjShape[0][0] * this.attr.nextTime) + this.attr.minusSpeed;
        randomPatternAttr.endTime = i9;
        randomModel.eventEndTime = i9;
        boolean z = this.attr.shapeIdx >= 3;
        int i10 = 1;
        while (true) {
            int i11 = i10;
            if (i11 < randomObjShape.length) {
                int i12 = 0;
                while (true) {
                    int i13 = i12;
                    if (i13 < randomObjShape[i11].length) {
                        randomModel.mGraphicCell.oneDotSetting(i8, 0, randomModel.mGraphicCell.getInitObjAttr((-i7) + ((this.attr.offsetX + (i11 - 1)) * i6), i7 - ((this.attr.offsetY + i13) * i6), 0.0f, 1.0f), i6, i6, z);
                        i8 += 48;
                        i12 = i13 + 1;
                    }
                }
                i10 = i11 + 1;
            } else {
                randomModel.mGraphicCell.setAttrBuffer(0, randomModel.mPatternSetting.createPattern(this.attr.colorTheme, randomModel.mGraphicCell.getAttrBuffer(0), new int[][]{new int[]{0, 0, i, i2, i3, i4, i5, 0}}, this.attr.mConst.objColor, randomObjShape[1].length, true, this.attr.isReverse, this.attr.amount));
                randomModel.mGraphicCell.eventTimer = this.SystemTimer;
                randomModel.objCntX = randomObjShape.length - 1;
                randomModel.objCntY = randomObjShape[1].length;
                randomModel.setMotionThread(0, this.attr.speed);
                synchronized (this.attr.randomPatternList) {
                    this.attr.randomPatternList.remove(Integer.valueOf(this.attr.arrIdx));
                    this.attr.randomPatternList.put(Integer.valueOf(this.attr.arrIdx), randomModel);
                    this.isRunning = false;
                }
                return;
            }
        }
    }
}
package com.reandroid.wallpaper.luminousdots.utils;

import com.reandroid.wallpaper.luminousdots.classes.Const;
import com.reandroid.wallpaper.luminousdots.classes.RandomModel;
import com.reandroid.wallpaper.luminousdots.classes.RandomPatternAttr;

public class RandomPatternThread extends Thread {
    public long SystemTimer;
    private RandomPatternAttr attr;
    public boolean isRunning = true;

    public RandomPatternThread(RandomPatternAttr randomPatternAttr) {
        this.attr = randomPatternAttr;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        int[][] randomObjShape = this.attr.mConst.getRandomObjShape(this.attr.patternIdx);
        RandomModel randomModel = new RandomModel(this.attr.mConst, randomObjShape.length - 1, randomObjShape[1].length);
        int i = this.attr.colorIdx;
        int i2 = this.attr.alphaLv;
        int i3 = this.attr.patternIdx;
        int i4 = this.attr.startTime;
        int i5 = this.attr.endTime;
        int i6 = ((int) Const.diagonalXY) / 32;
        int i7 = i6 * 16;
        int i8 = 0;
        randomModel.eventStartTime = this.attr.startTime + this.attr.nextTime;
        RandomPatternAttr randomPatternAttr = this.attr;
        int i9 = (this.attr.startTime * 2) + (randomObjShape[0][0] * this.attr.nextTime) + this.attr.minusSpeed;
        randomPatternAttr.endTime = i9;
        randomModel.eventEndTime = i9;
        boolean z = this.attr.shapeIdx >= 3;
        for (int i10 = 1; i10 < randomObjShape.length; i10++) {
            for (int i12 = 0; i12 < randomObjShape[i10].length; i12++) {
                randomModel.mGraphicCell.oneDotSetting(
                        i8,
                        0,
                        randomModel.mGraphicCell.getInitObjAttr(
                                (-i7) + ((this.attr.offsetX + (i10 - 1)) * i6),
                                i7 - ((this.attr.offsetY + i12) * i6),
                                0.0f,
                                1.0f),
                        i6,
                        i6,
                        z);
                i8 += 48;
            }
        }

        randomModel.mGraphicCell.setAttrBuffer(0, randomModel.mPatternSetting.createPattern(this.attr.colorTheme, randomModel.mGraphicCell.getAttrBuffer(0), new int[][]{new int[]{0, 0, i, i2, i3, i4, i5, 0}}, this.attr.mConst.objColor, randomObjShape[1].length, true, this.attr.isReverse, this.attr.amount));
        randomModel.mGraphicCell.eventTimer = this.SystemTimer;
        randomModel.objCntX = randomObjShape.length - 1;
        randomModel.objCntY = randomObjShape[1].length;
        randomModel.setMotionThread(0, this.attr.speed);
        synchronized (this.attr.randomPatternList) {
            this.attr.randomPatternList.remove(Integer.valueOf(this.attr.arrIdx));
            this.attr.randomPatternList.put(Integer.valueOf(this.attr.arrIdx), randomModel);
            this.isRunning = false;
        }
    }
}
