package com.setu.bloodcellanalyser;

public class PixelGroup
{
    int root = -1;
    int color; // 1 = red, 2 = white/purple
    int pixelCount, cellCount;
    int LBound, RBound, UBound, DBound;
    public PixelGroup(int root, int color, int imageWidth, int imageHeight)
    {
        this.root = root;
        this.color = color;
        this.LBound = imageWidth; //
        this.UBound = imageHeight; // set low-end bounds to max value
        this.pixelCount = 1;
    }
    public void add(int x, int y, int color)
    {
        if(color != this.color) return;
        if(x < LBound) LBound = x;
        if(x > RBound) RBound = x;
        if(y < UBound) UBound = y;
        if(y > DBound) DBound = y;
        pixelCount++;
    }
    public void countCells(int maxSize)
    {
        cellCount = pixelCount / maxSize;
    }
}
