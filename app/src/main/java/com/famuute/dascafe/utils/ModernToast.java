package com.famuute.dascafe.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.famuute.dascafe.R;

public class ModernToast {
    
    public static void showSuccess(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_check_circle, R.drawable.toast_background);
    }
    
    public static void showError(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_error, R.drawable.toast_error_background);
    }
    
    public static void showInfo(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_info, R.drawable.toast_info_background);
    }
    
    private static void showCustomToast(Context context, String message, int iconRes, int backgroundRes) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.custom_toast, null);
        
        ImageView icon = layout.findViewById(R.id.toast_icon);
        TextView text = layout.findViewById(R.id.toast_message);
        
        icon.setImageResource(iconRes);
        text.setText(message);
        layout.setBackgroundResource(backgroundRes);
        
        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }
}
