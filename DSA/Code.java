import java.util.Arrays;

interface Solution {
    void run();
}


class CyclicSort implements Solution {
    @Override
    public void run() {
        int[] arr = { 9, 7, 7, 6, 5, 4, 3, 2, 1 };
        sort(arr);
        System.out.println(Arrays.toString(arr));
    }

    private void sort(int[] arr) {
        int n = arr.length, i = 0;
        while (i < n) {
            int home = arr[i] - 1;
            if (arr[i] != arr[home])
                swap(arr, i, home);
            else
                i++;

            System.out.println("[i = " + i + "] : " + Arrays.toString(arr));
        }
    }

    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }
    
}

class FindErrorNums implements Solution {
    @Override
    public void run() {
        int[] arr = { 9, 7, 7, 6, 5, 4, 3, 2, 1 };
        System.out.println(Arrays.toString(findErrorNums(arr)));  
    }

    static int[] findErrorNums(int[] nums) {
        int i = 0;
        while (i < nums.length) {
            int home = nums[i] - 1;
            if (nums[i] != nums[home])
                swap(nums, i, home); // seat it
            else
                i++;
        }
        for (i = 0; i < nums.length; i++) // the one wrong seat: it holds
            if (nums[i] != i + 1)
                return new int[] { nums[i], i + 1 }; // number is missing
        return new int[0];
    }

    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }
    
}

class MaxProduct implements Solution {

    @Override
    public void run() {
        int[] arr = {2, 3, -2, 4, -1};
        System.out.println(solve(arr));
    }

    private int solve(int[] arr) {
        int low = arr[0], high = arr[0], best = arr[0];
        
        for(int i=1;i<arr.length;i++) {
            int x = arr[i];
            int a = high * x, b = low * x;
            high = Math.max(x, Math.max(a, b));
            low = Math.min(x, Math.min(a, b));
            best = Math.max(best, high);
        }

        return best;
    }
}



class BestSubarrayEndingHere implements Solution {

    @Override
    public void run() {
        int[] arr = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        System.out.println(maxSum(arr));
        System.out.println(maxSubArray(arr));
    }

    private int maxSum(int[] arr) {
        int max = arr[0], prevSum = 0, i = 0, n = arr.length;


        while(i < n) {
            if(prevSum < 0) prevSum = 0;
            prevSum += arr[i];
            max = Math.max(prevSum, max);
            i++;
        }

        return max;
    }

    private int maxSubArray(int[] arr) {
        int endingHere = arr[0], best = arr[0];
        for(int i=1;i<arr.length;i++) {
            endingHere = Math.max(arr[i], endingHere + arr[i]);
            best = Math.max(best, endingHere);
        }
        return best;
    }
    
}

// greater than n/x (result will x - 1)
class BoyerMooreVotingAlgorithmMajorityElement implements Solution {

    @Override
    public void run() {
        int[][] testCases = {
            {2, 2, 1, 1, 1, 2},
            {3, 3, 4, 2, 4, 4, 2, 4, 4},
            {1, 2, 3, 2, 1, 3, 2},
            {5},
            {},
            {7, 7, 7, 7, 7, 1, 1},
            {1, 1, 2, 2, 3, 3}
        };

        for (int[] arr : testCases) {
            System.out.println(Arrays.toString(arr) + " -> " + solve(arr));
        }
    }

    private int solve(int[] arr) {
        if (arr.length == 0)
            return -1;

        int candidate = arr[0], count = 1;

        for(int i=0;i<arr.length;i++) {
            if(count == 0) {
                candidate = arr[i];
                count++;
            } else if(arr[i] == candidate) count++;
            else count--;
        }

        int tc = 0;
        for(int el: arr) tc += el == candidate ? 1 : 0;
        return tc > arr.length / 2 ? candidate : -1;
    }
    

    private int[] majorityElement2(int[] arr) {
        int c1 = 0, c2 = 1, v1 =0, v2 = 0;
        for(int x: arr) {
            if(x== c1) v1++;
            else if(x == c2) v2++;
            else if(v1 == 0) {c1 = x; v1 = 1;}
            else if(v2 == 0) {c2 = x; v2 = 1; }
            else { v1--; v2--; }
        }


        int cnt1 = 0, cnt2 = 0;
        for(int x: arr) {
            cnt1 += x == c1 ? 1 : 0;
            cnt2 += x == c2 ? 1: 0;
        }

        int[] ans = {-1, -1};
        if(cnt1 > arr.length / 3) ans[0] = c1;
        if(cnt2 > arr.length / 3) ans[1] = c2;
        return ans;
    }
}



public class Code {
    public static void main(String[] args) {
        // new CyclicSort().run();
        // new FindErrorNums().run();
        // new BestSubarrayEndingHere().run();
        // new MaxProduct().run();
        new BoyerMooreVotingAlgorithmMajorityElement().run();
    }

    

    
}