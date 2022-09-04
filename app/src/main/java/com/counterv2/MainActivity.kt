package com.counterv2

import android.content.Context
import android.graphics.Color
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.*
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.counterv2.R
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : AppCompatActivity() {

    private lateinit var counterValueText: TextView
    private lateinit var counterTargetEditText: EditText
    private lateinit var decrementValueButton: Button

    private lateinit var titleActivityView: View
    private lateinit var counterActivityView: View
    private lateinit var settingsActivityView: View

    private lateinit var counterTargetCheckBox: CheckBox
    private lateinit var useMediaKeyUpCheckBox: CheckBox
    private lateinit var vibrateOnClickCheckbox: CheckBox
    private lateinit var soundEffectsOnCheckBox: CheckBox
    private lateinit var decrementCountCheckBox: CheckBox

    private lateinit var systemVibrator: Vibrator
    private lateinit var audioManager: AudioManager

    private lateinit var buttonPressAudio: MediaPlayer
    private lateinit var alertEffectAudio: MediaPlayer

    private lateinit var mScreenEndAd: AdView
    private var mResetButtonInterstitialAd: InterstitialAd? = null
    private var mDropDownButtonInterstitialAd: InterstitialAd? = null

    private var counterValueNumber: Int = 0

    @Suppress("DEPRECATION")
    @RequiresApi(Build.VERSION_CODES.N)
    @Override
    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MobileAds.initialize(this) { }

        loadAndShowScreenBottomBannerAd()
        loadDropDownButtonInterstitialAd()
        loadResetButtonInterstitialAd()

        counterValueText = findViewById(R.id.counterValue_text)
        counterTargetEditText = findViewById(R.id.counterTarget_editText)

        titleActivityView = findViewById(R.id.titleActivity_view)
        counterActivityView = findViewById(R.id.counterActivity_view)
        settingsActivityView = findViewById(R.id.settingsActivity_view)

        counterTargetCheckBox = settingsActivityView.findViewById(R.id.counterTarget_checkBox)
        vibrateOnClickCheckbox = settingsActivityView.findViewById(R.id.vibrateOnIncrement_checkBox)
        soundEffectsOnCheckBox = settingsActivityView.findViewById(R.id.soundEffectsOn_checkBox)
        useMediaKeyUpCheckBox = settingsActivityView.findViewById(R.id.useMediaKeyUp_checkBox)
        decrementCountCheckBox = settingsActivityView.findViewById(R.id.decrementCount_checkBox)

        decrementValueButton = counterActivityView.findViewById(R.id.decrementValue_button)

        systemVibrator = (getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)

        buttonPressAudio = MediaPlayer.create(this, R.raw.click)

        alertEffectAudio = MediaPlayer.create(this, R.raw.alert)

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        onClickListeners()
    }

    private fun onClickListeners()
    {
        val dropDownButton = findViewById<Button>(R.id.dropDown_button)

        dropDownButton.setOnClickListener {
            toggleSettingsActivityView()
            toggleCounterTargetLayout()
        }

        val incrementButton = findViewById<Button>(R.id.incrementValue_button)

        incrementButton.setOnClickListener {
            incrementCount()
        }

        val resetButton = findViewById<Button>(R.id.resetValue_button)

        resetButton.setOnClickListener {
            resetCount()
        }

        val decrementButton = findViewById<Button>(R.id.decrementValue_button)

        decrementButton.setOnClickListener {
            decrementCount()
        }
    }

    private fun incrementCount()
    {
        counterValueNumber++
        counterValueText.text = counterValueNumber.toString()

        onCounterTargetReached()

        if (soundEffectsOnCheckBox.isChecked)
        {
            buttonPressAudio.start()
        }

        if (vibrateOnClickCheckbox.isChecked)
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            { systemVibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)) }
        }
    }

    private fun decrementCount()
    {
        if (counterValueText.text.toString() != "0")
        {
            counterValueNumber--
            counterValueText.text = counterValueNumber.toString()

            if (soundEffectsOnCheckBox.isChecked)
            {
                buttonPressAudio.start()
            }

            if (vibrateOnClickCheckbox.isChecked)
            {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                { systemVibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)) }
            }
        }
    }

    private fun resetCount()
    {
        if (counterValueText.text.toString().toInt() >= 11)
        {
            showResetButtonInterstitialAd()
        }

        buttonPressAudio.start()

        counterValueNumber = 0
        counterValueText.text = counterValueNumber.toString()

        counterTargetEditText.setTextColor(Color.parseColor("#FFFFFFFF"))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        { systemVibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)) }
    }

    private fun onCounterTargetReached()
    {

        if (counterTargetCheckBox.isChecked)
        {
            if (counterValueText.text.toString() == counterTargetEditText.text.toString())
            {
                counterTargetEditText.setTextColor(Color.parseColor("#008DFF"))
                alertEffectAudio.start()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                { systemVibrator.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE)) }
            }
        }
    }

    private fun toggleCounterTargetLayout()
    {
        if (counterTargetCheckBox.isChecked)
        {
            counterTargetEditText.visibility = View.VISIBLE
        }

        else if (!counterTargetCheckBox.isChecked)
        {
            counterTargetEditText.visibility = View.INVISIBLE
        }

        if (decrementCountCheckBox.isChecked)
        {
            decrementValueButton.visibility = View.VISIBLE
        }

        else if (!decrementCountCheckBox.isChecked)
        {
            decrementValueButton.visibility = View.INVISIBLE
        }
    }

    private fun toggleCounterActivityView()
    {
        var showAd = true

        if (counterActivityView.visibility == View.VISIBLE)
        {
            counterActivityView.visibility = View.INVISIBLE
            showAd = true
        }

        else if (counterActivityView.visibility == View.INVISIBLE)
        {
            counterActivityView.visibility = View.VISIBLE

            if (showAd)
            {
                showDropDownInterstitialAd()
                showAd = false
            }
        }
    }

    private fun toggleSettingsActivityView()
    {
        val activityTitle = titleActivityView.findViewById<TextView>(R.id.activityTitle_textview)
        val dropDownButton = titleActivityView.findViewById<Button>(R.id.dropDown_button)

        if (settingsActivityView.visibility == View.VISIBLE)
        {
            settingsActivityView.visibility = View.INVISIBLE

            dropDownButton.setBackgroundResource(R.drawable.layer_icon_arrow_down)
            activityTitle.setText(R.string.counter_activity_name)

            toggleCounterActivityView()
        }

        else if (settingsActivityView.visibility == View.INVISIBLE)
        {
            settingsActivityView.visibility = View.VISIBLE

            dropDownButton.setBackgroundResource(R.drawable.layer_icon_arrow_up)
            activityTitle.setText(R.string.settings_activity_name)

            toggleCounterActivityView()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean
    {
        return when(event?.keyCode)
        {
            KeyEvent.KEYCODE_VOLUME_UP->
            {
                if (useMediaKeyUpCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    incrementCount()
                }

                true
            }

            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE->
            {
                if (useMediaKeyUpCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    incrementCount()
                }

                true
            }

            KeyEvent.KEYCODE_MEDIA_NEXT->
            {
                if (useMediaKeyUpCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    incrementCount()
                }

                true
            }

            KeyEvent.ACTION_UP->
            {
                if (useMediaKeyUpCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    incrementCount()
                }

                true
            }

            KeyEvent.ACTION_DOWN->
            {
                if (useMediaKeyUpCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    incrementCount()
                }

                true
            }

            KeyEvent.KEYCODE_VOLUME_DOWN->
            {
                if (decrementCountCheckBox.isChecked)
                {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE)
                    decrementCount()
                }

                true
            }

            else ->
            {
                super.onKeyDown(keyCode, event)
            }
        }
    }

    private fun loadResetButtonInterstitialAd()
    {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(this,getString(R.string.AdMobInterstitialID_resetButtonInterstitialAd), adRequest, object : InterstitialAdLoadCallback()
        {
            override fun onAdLoaded(interstitialAd: InterstitialAd)
            {
                mResetButtonInterstitialAd = interstitialAd

                mResetButtonInterstitialAd?.fullScreenContentCallback = object: FullScreenContentCallback()
                {
                    override fun onAdDismissedFullScreenContent()
                    {
                        loadResetButtonInterstitialAd()
                    }
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError)
            {
                mResetButtonInterstitialAd = null
            }

        })
    }

    private fun showResetButtonInterstitialAd()
    {
        if (mResetButtonInterstitialAd != null)
        {
            mResetButtonInterstitialAd?.show(this)
        }
    }

    private fun loadDropDownButtonInterstitialAd()
    {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(this,getString(R.string.AdMobInterstitialID_dropDownButtonInterstitialAd), adRequest, object : InterstitialAdLoadCallback()
        {
            override fun onAdLoaded(interstitialAd: InterstitialAd)
            {
                mDropDownButtonInterstitialAd = interstitialAd

                mDropDownButtonInterstitialAd?.fullScreenContentCallback = object: FullScreenContentCallback()
                {
                    override fun onAdDismissedFullScreenContent()
                    {
                        loadDropDownButtonInterstitialAd()
                    }
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError)
            {
                mDropDownButtonInterstitialAd = null
            }

        })
    }

    private fun showDropDownInterstitialAd()
    {
        if (mDropDownButtonInterstitialAd != null)
        {
            mDropDownButtonInterstitialAd?.show(this)
        }
    }

    private fun loadAndShowScreenBottomBannerAd()
    {
        val adRequest = AdRequest.Builder().build()

        val screenEndAd = AdView(this)
        screenEndAd.setAdSize(AdSize.BANNER)
        screenEndAd.adUnitId = getString(R.string.AdMobBannerID_screenEndBannerAd)

        mScreenEndAd = findViewById(R.id.screen_end_adView)
        mScreenEndAd.loadAd(adRequest)
    }
}
