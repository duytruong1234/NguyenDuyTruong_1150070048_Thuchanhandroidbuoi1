    package com.example.teofirstappduytruong;
    import android.animation.ObjectAnimator;
    import android.os.Bundle;
    import android.view.View;
    import android.view.animation.AccelerateDecelerateInterpolator;
    import android.widget.Button;
    import android.widget.ImageView;
    import android.widget.TextView;
    import androidx.appcompat.app.AppCompatActivity;
    import java.util.Random;

    public class DiceActivity extends AppCompatActivity {

        private TextView tvNumber;
        private ImageView ivDice;
        private Button btnRoll;
        private Random random;

        // Mảng chứa tên các hình ảnh xúc xắc (cần có file PNG trong res/drawable)
        // Tên file: dice1.png, dice2.png, dice3.png, dice4.png, dice5.png, dice6.png
        private int[] diceImages = {
                R.drawable.dice1,  // dice1.png
                R.drawable.dice2,  // dice2.png
                R.drawable.dice3,  // dice3.png
                R.drawable.dice4,  // dice4.png
                R.drawable.dice5,  // dice5.png
                R.drawable.dice6   // dice6.png
        };

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_dice);

            // Khởi tạo các thành phần
            tvNumber = findViewById(R.id.tvNumber);
            ivDice = findViewById(R.id.ivDice);
            btnRoll = findViewById(R.id.btnRoll);
            random = new Random();

            // Xử lý sự kiện nhấn nút
            btnRoll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    rollDice();
                }
            });

            // Cho phép nhấn vào xúc xắc để tung
            ivDice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    rollDice();
                }
            });
        }

        private void rollDice() {
            // Vô hiệu hóa nút trong khi animation chạy
            btnRoll.setEnabled(false);
            ivDice.setClickable(false);

            // Tạo hiệu ứng quay 360 độ x 2
            ObjectAnimator rotateAnimator = ObjectAnimator.ofFloat(ivDice, "rotation", 0f, 720f);
            rotateAnimator.setDuration(600);
            rotateAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

            // Tạo hiệu ứng scale (phóng to rồi thu nhỏ)
            ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(ivDice, "scaleX", 1f, 1.4f, 1f);
            scaleXAnimator.setDuration(600);

            ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(ivDice, "scaleY", 1f, 1.4f, 1f);
            scaleYAnimator.setDuration(600);

            // Hiệu ứng mờ dần
            ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(ivDice, "alpha", 1f, 0.3f, 1f);
            alphaAnimator.setDuration(600);

            // Bắt đầu tất cả animation
            rotateAnimator.start();
            scaleXAnimator.start();
            scaleYAnimator.start();
            alphaAnimator.start();

            // Hiệu ứng thay đổi số ngẫu nhiên trong khi quay
            final int[] counter = {0};
            final Runnable numberChanger = new Runnable() {
                @Override
                public void run() {
                    if (counter[0] < 10) {
                        int tempNum = random.nextInt(6) + 1;
                        tvNumber.setText(String.format("%02d", tempNum));
                        counter[0]++;
                        ivDice.postDelayed(this, 50);
                    }
                }
            };
            numberChanger.run();

            // Sau khi animation kết thúc, hiển thị kết quả cuối cùng
            ivDice.postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Random số từ 1-6
                    int diceNumber = random.nextInt(6) + 1;

                    // Cập nhật số hiển thị
                    tvNumber.setText(String.format("%02d", diceNumber));

                    // Cập nhật hình ảnh xúc xắc
                    ivDice.setImageResource(diceImages[diceNumber - 1]);

                    // Bật lại nút
                    btnRoll.setEnabled(true);
                    ivDice.setClickable(true);
                }
            }, 600);
        }
    }