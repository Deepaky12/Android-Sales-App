package com.technos.salesperson.ONLINEQC;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.R;

public class QCSplashscreen extends AppCompatActivity {

    private TextView text;
    private RelativeLayout main;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qcsplashscreen);

        text = findViewById(R.id.text);

        // Ensure initial visibility is set
        text.setVisibility(View.VISIBLE);

        // Make the text visible immediately but fully transparent
        text.setAlpha(0f);

        // Wait 2 seconds before starting animation
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Start the animation after 2 seconds
                animateViews();
            }
        }, 2000); // 2 seconds delay
    }

    private void animateViews() {
        // Create ObjectAnimators for alpha
        ObjectAnimator textAlpha = ObjectAnimator.ofFloat(text, "alpha", 0f, 1f);

        // Create an AnimatorSet to play animations together
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(textAlpha);
        animatorSet.setDuration(800); // Set duration for animations (800ms = 0.8 seconds)
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // Set up listener to start new activity after animation completes
        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {
            }

            @Override
            public void onAnimationEnd(Animator animator) {
                // Wait for 2 seconds after animation ends, then start the next activity
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        startNextActivity();
                    }
                }, 500); // Wait 2 more seconds before starting the next activity
            }

            @Override
            public void onAnimationCancel(Animator animator) {
            }

            @Override
            public void onAnimationRepeat(Animator animator) {
            }
        });

        animatorSet.start();
    }

    private void startNextActivity() {
        // Start the next activity
        Intent intent = new Intent(QCSplashscreen.this, QCLogin.class); // Replace QCLogin with your target activity
        startActivity(intent);
        finish(); // Finish current activity to prevent going back
    }
}
