package com.famuute.dascafe.utils;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.famuute.dascafe.R;

public class ModernNotification {
    
    public static void showSuccessDialog(Context context, String title, String message) {
        showCustomDialog(context, title, message, R.drawable.ic_check_circle, R.color.cafe_primary);
    }
    
    public static void showErrorDialog(Context context, String title, String message) {
        showCustomDialog(context, title, message, R.drawable.ic_error, R.color.error_color);
    }
    
    public static void showInfoDialog(Context context, String title, String message) {
        showCustomDialog(context, title, message, R.drawable.ic_info, R.color.cafe_accent);
    }
    
    private static void showCustomDialog(Context context, String title, String message, int iconRes, int colorRes) {
        Dialog dialog = new Dialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.custom_notification_dialog, null);
        
        ImageView icon = view.findViewById(R.id.dialog_icon);
        TextView titleText = view.findViewById(R.id.dialog_title);
        TextView messageText = view.findViewById(R.id.dialog_message);
        Button okButton = view.findViewById(R.id.dialog_button);
        
        icon.setImageResource(iconRes);
        icon.setColorFilter(context.getResources().getColor(colorRes));
        titleText.setText(title);
        messageText.setText(message);
        
        okButton.setOnClickListener(v -> dialog.dismiss());
        
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }
    
    public static void showModernToast(Context context, String message, boolean isSuccess) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_SHORT);
        View toastView = toast.getView();
        if (toastView != null) {
            toastView.setBackgroundResource(R.drawable.toast_background);
            TextView textView = toastView.findViewById(android.R.id.message);
            if (textView != null) {
                textView.setTextColor(context.getResources().getColor(R.color.white));
                textView.setTextSize(16);
                textView.setPadding(24, 16, 24, 16);
            }
        }
        toast.show();
    }
    
    // Quick success toast
    public static void showSuccessToast(Context context, String message) {
        showModernToast(context, "✓ " + message, true);
    }
    
    // Quick error toast
    public static void showErrorToast(Context context, String message) {
        showModernToast(context, "✗ " + message, false);
    }
}
