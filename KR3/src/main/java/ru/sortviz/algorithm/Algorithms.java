package ru.sortviz.algorithm;
import java.util.function.Consumer;
public enum Algorithms {
    BUBBLE(Algorithms::bubble), QUICK(Algorithms::quick), MERGE(Algorithms::merge);
    private final SortAlgorithm strategy;
    Algorithms(SortAlgorithm strategy) { this.strategy = strategy; }
    public SortAlgorithm strategy() { return strategy; }
    private static void emit(int[] a, Consumer<int[]> step) { step.accept(a.clone()); }
    private static void swap(int[] a, int i, int j, Consumer<int[]> step) {
        if (i != j && a[i] != a[j]) {
            int t = a[i]; a[i] = a[j]; a[j] = t;
            emit(a, step);
        }
    }
    private static void bubble(int[] a, Consumer<int[]> step) {
        for (int end = a.length - 1; end > 0; end--) {
            boolean changed = false;
            for (int i = 0; i < end; i++) if (a[i] > a[i+1]) {
                swap(a, i, i+1, step); changed = true;
            }
            if (!changed) break;
        }
    }
    private static void quick(int[] a, Consumer<int[]> step) { quick(a, 0, a.length-1, step); }
    private static void quick(int[] a, int lo, int hi, Consumer<int[]> step) {
        if (lo >= hi) return;
        int i = lo, j = hi, pivot = a[lo+(hi-lo)/2];
        while (i <= j) {
            while (a[i] < pivot) i++;
            while (a[j] > pivot) j--;
            if (i <= j) { swap(a, i, j, step); i++; j--; }
        }
        if (lo < j) quick(a, lo, j, step);
        if (i < hi) quick(a, i, hi, step);
    }
    private static void merge(int[] a, Consumer<int[]> step) {
        merge(a, new int[a.length], 0, a.length, step);
    }
    private static void merge(int[] a, int[] buf, int lo, int hi, Consumer<int[]> step) {
        if (hi-lo < 2) return;
        int mid = lo+(hi-lo)/2;
        merge(a,buf,lo,mid,step); merge(a,buf,mid,hi,step);
        int i=lo,j=mid,k=lo;
        while(i<mid && j<hi) buf[k++]=a[i]<=a[j]?a[i++]:a[j++];
        while(i<mid) buf[k++]=a[i++];
        while(j<hi) buf[k++]=a[j++];
        boolean changed=false;
        for(k=lo;k<hi;k++) { if(a[k]!=buf[k]) changed=true; a[k]=buf[k]; }
        if(changed) emit(a,step);
    }
}
