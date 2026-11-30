import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;


public class RainyCampus {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        int n = Integer.parseInt(st.nextToken());
        int p = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        int[][] out = new int[m][n + 1];
        int[][] in = new int[m][n + 1];

        for(int i = 0 ; i < p ; i++){
            st = new StringTokenizer(br.readLine());
            int prev = 0;

            for(int j = 0 ; j < m ; j++){
                int curr = Integer.parseInt(st.nextToken());

                if(curr == 0){
                    continue;
                }

                if(prev != 0 && prev != curr){
                    out[j][prev]++;
                    in[j][curr]++;
                }

                prev = curr;
            }
        }
        int left[] = new int[n + 1];
        int ans = 0;

        for(int j = 1 ; j < m ; j++){
            for(int k = 1 ; k <= n ; k++){
                if(left[k] < out[j][k]){
                    ans += out[j][k] - left[k];
                    left[k] = out[j][k];
                }
                left[k] -= out[j][k];
                left[k] += in[j][k];
            }
        }
        System.out.println(ans + "\n");
    }
}
