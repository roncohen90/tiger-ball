package com.roncohen.tigerball;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener
{
    private TextView textView;
    private Button btnPlay;
    private SharedPreferences prefs;
    private CheckBox checkBox;
    private int level;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        btnPlay = (Button) findViewById(R.id.btnPlay);
        btnPlay.setOnClickListener(this);
        prefs=this.getSharedPreferences("mydata",this.MODE_PRIVATE);
        level=prefs.getInt("numlevel",1);
        textView= (TextView) findViewById(R.id.textView);
        textView.setText("highest Level:"+level);

    }

    @Override
    public void onClick(View v)
    {
        Intent intent = new Intent(this, GameActivity.class);

        startActivity(intent);
        finish();

    }

    public void onRadioButtonClicked(View view) {

        // Is the button now checked?
        boolean checked = ((RadioButton) view).isChecked();

//        // Check which radio button was clicked
//        switch(view.getId()) {
//            case R.id.rdbWith:
//                if (checked)
//                {
//                    SharedPreferences prefs = this.getSharedPreferences("mydata", Context.MODE_PRIVATE);
//                    SharedPreferences.Editor editor = prefs.edit();
//                    editor.putBoolean("sound", true);
//                    editor.commit();
//                }
//                break;
//            case R.id.rdWithout:
//                if (checked)
//                {
//                    SharedPreferences prefs = this.getSharedPreferences("mydata", Context.MODE_PRIVATE);
//                    SharedPreferences.Editor editor = prefs.edit();
//                    editor.putBoolean("sound",false);
//                    editor.commit();
//                }
//                break;
//        }
        // Check which radio button was clicked
        int id = view.getId();
        boolean soundSetting = false;

        if (id == R.id.rdbWith) {
            soundSetting = true;
        } else if (id == R.id.rdWithout) {
            soundSetting = false;
        }

// אם רדיו באטן כלשהו נבחר, שמור את ההגדרות
        if (checked) {
            SharedPreferences prefs = this.getSharedPreferences("mydata", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            // שמירת ההגדרה הנכונה בהתאם לכפתור שנבחר
            editor.putBoolean("sound", soundSetting);

            // שימוש ב-apply() מומלץ על פני commit() לרוב המקרים
            // apply() שומר בצורה אסינכרונית ומהיר יותר
            editor.apply();
        }
    }

}