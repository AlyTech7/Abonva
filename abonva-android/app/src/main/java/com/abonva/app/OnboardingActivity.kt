package com.abonva.app

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class OnboardingActivity : AppCompatActivity() {
    private var page = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionStore.onboardingDone(this)) {
            goLogin()
            return
        }
        if (SessionStore.token(this) != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_onboarding)
        val titles = listOf(
            getString(R.string.onboarding_title_1),
            getString(R.string.onboarding_title_2),
            getString(R.string.onboarding_title_3),
        )
        val bodies = listOf(
            getString(R.string.onboarding_body_1),
            getString(R.string.onboarding_body_2),
            getString(R.string.onboarding_body_3),
        )
        val title = findViewById<TextView>(R.id.onboardingTitle)
        val body = findViewById<TextView>(R.id.onboardingBody)
        val next = findViewById<MaterialButton>(R.id.onboardingNext)
        val skip = findViewById<MaterialButton>(R.id.onboardingSkip)

        fun render() {
            title.text = titles[page]
            body.text = bodies[page]
            next.text = if (page == titles.lastIndex) {
                getString(R.string.onboarding_start)
            } else {
                getString(R.string.onboarding_next)
            }
        }
        render()
        skip.setOnClickListener { finishOnboarding() }
        next.setOnClickListener {
            if (page >= titles.lastIndex) finishOnboarding()
            else {
                page++
                render()
            }
        }
    }

    private fun finishOnboarding() {
        SessionStore.setOnboardingDone(this)
        goLogin()
    }

    private fun goLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
