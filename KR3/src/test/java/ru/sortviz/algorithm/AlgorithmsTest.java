package ru.sortviz.algorithm;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
class AlgorithmsTest {
    static Stream<Arguments> cases() {
        int[][] inputs={{},{7},{1,2,3,4},{4,3,2,1},{4,1,4,0},{Integer.MAX_VALUE,0,Integer.MIN_VALUE,-1}};
        return Arrays.stream(Algorithms.values()).flatMap(a->Arrays.stream(inputs).map(x->Arguments.of(a,x)));
    }
    @ParameterizedTest @MethodSource("cases")
    void sortsLikeArraysSort(Algorithms a,int[] input) {
        int[] work=input.clone(), expected=input.clone(); Arrays.sort(expected);
        a.strategy().sort(work,f->{});
        assertArrayEquals(expected,work);
    }
    @ParameterizedTest @MethodSource("cases")
    void observerReceivesIndependentFrames(Algorithms a,int[] input) {
        int[] work=input.clone(); List<int[]> frames=new ArrayList<>(), copies=new ArrayList<>();
        a.strategy().sort(work,f->{assertNotSame(work,f); frames.add(f); copies.add(f.clone());});
        int[] result=input.clone(); Arrays.sort(result);
        assertArrayEquals(result,work);
        if(!Arrays.equals(input,result)) {assertFalse(frames.isEmpty()); assertArrayEquals(result,frames.get(frames.size()-1));}
        Arrays.fill(work,99);
        for(int i=0;i<frames.size();i++) {
            assertArrayEquals(copies.get(i),frames.get(i));
            int[] sorted=frames.get(i).clone(); Arrays.sort(sorted); assertArrayEquals(result,sorted);
            if(i>0) assertNotSame(frames.get(i-1),frames.get(i));
        }
    }
}
