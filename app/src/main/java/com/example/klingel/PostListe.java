package com.example.klingel;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class PostListe {

    public static void laden(final Activity activity, Query query,
                             final LinearLayout liste, final String suchText) {
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot ergebnis) {
                liste.removeAllViews();

                for (final QueryDocumentSnapshot post : ergebnis) {
                    String text = post.getString("title") + "\n" + post.getString("location");

                    if (!text.toLowerCase().contains(suchText.toLowerCase())) {
                        continue;
                    }

                    Button button = new Button(activity);
                    button.setText(text);
                    button.setAllCaps(false);
                    button.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(activity, DetailActivity.class);
                            intent.putExtra("postId", post.getId());
                            activity.startActivity(intent);
                        }
                    });
                    liste.addView(button);
                }
            }
        });
    }
}