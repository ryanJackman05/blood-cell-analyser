package com.setu.bloodcellanalyser;

public class PixelDisjointSet
{
    int[] parents;


    public PixelDisjointSet(int length)
    {
        this.parents = new int[length];
        for (int i = 0; i < parents.length; i++) {
            parents[i] = i;
        }
    }
    public int getRoot(int i)
    {
        if(parents[i] == -1) return -1;
        while (parents[i] != i){
            i = parents[i];
        }
        return i;
    }
    void Union(int i, int j) { // join two pixels if parents are not same
        //Get roots of pixels
        int r1 = getRoot(i); // root of i
        int r2 = getRoot(j); // root of j
        //Union the sets by making one parent priority
        if (r1 != r2) {
            parents[r2] = r1; // parents[r2] is numerically identical to r2, but is also a direct reference to the parent in the set
            // i.e:  "r2=r1" wouldn't work
        }
    }
}
