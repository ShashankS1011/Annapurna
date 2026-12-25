package com.example.annapurna;

import android.content.Context;
import android.widget.ImageView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class QrCodeDialogHelper {

    public static void showShareQrDialog(Context context) {
        ImageView imageView = new ImageView(context);
        imageView.setImageResource(R.drawable.download_qr);
        int padding = (int) (16 * context.getResources().getDisplayMetrics().density);
        imageView.setPadding(padding, padding, padding, padding);

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.share_qr_dialog_title)
                .setMessage(R.string.share_qr_dialog_message)
                .setView(imageView)
                .setPositiveButton(R.string.btn_close, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
