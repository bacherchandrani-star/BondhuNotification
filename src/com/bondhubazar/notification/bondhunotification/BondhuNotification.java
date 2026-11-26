
package com.bondhubazar.notification.bondhunotification;

// Android Notification
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;

// Android Context
import android.content.Context;
import android.content.Intent;

// Android Build Version
import android.os.Build;

// App Inventor প্রয়োজনীয় ক্লাস
import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;

import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;

// Extension পরিচয়
@Extension(
    description = "Bondhu Bazar Notification Manager"
)

public class BondhuNotification
    extends AndroidNonvisibleComponent {

    // Android Context
    private Context context;

    // Notification Manager
    private NotificationManager notificationManager;

    // Notification Channel ID
    private static final String CHANNEL_ID =
        "bondhubazar_notifications";

    // Notification Channel Name
    private static final String CHANNEL_NAME =
        "Bondhu Bazar Notifications";

    // Constructor
    public BondhuNotification(ComponentContainer container) {

        super(container.$form());

        // Context সংগ্রহ
        context = container.$context();

        // Notification Manager সংগ্রহ
        notificationManager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        // Channel তৈরি
        CreateNotificationChannel();
    }

    // ==================================
    // ১. Notification Channel তৈরি
    // ==================================

    private void CreateNotificationChannel() {

        // Android 8 বা তার উপরে Channel প্রয়োজন
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                );

            channel.setDescription(
                "Bondhu Bazar Order and Offer Updates"
            );

            notificationManager.createNotificationChannel(
                channel
            );
        }
    }

    // ==================================
    // ২. Notification দেখানো
    // ==================================

    @SimpleFunction(
        description = "Show a notification"
    )
    public void ShowNotification(
        int notificationId,
        String title,
        String message
    ) {

        try {

            // খালি Title বা Message গ্রহণ নয়
            if (title == null || title.trim().isEmpty() ||
                message == null || message.trim().isEmpty()) {

                ErrorOccurred("Title and message are required");

                return;
            }

            // App খোলার Intent
            Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage(
                    context.getPackageName()
                );

            PendingIntent pendingIntent = null;

            if (intent != null) {

                intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                int pendingFlags =
                    PendingIntent.FLAG_UPDATE_CURRENT;

                if (Build.VERSION.SDK_INT >= 23) {

                    pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
                }

                pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    pendingFlags
                );
            }

            // Notification তৈরি
            Notification.Builder builder;

            if (Build.VERSION.SDK_INT >= 26) {

                builder = new Notification.Builder(
                    context,
                    CHANNEL_ID
                );

            } else {

                builder = new Notification.Builder(context);
            }

            builder.setContentTitle(title);

            builder.setContentText(message);

            // বড় Message পড়ার সুবিধা
            builder.setStyle(
                new Notification.BigTextStyle()
                    .bigText(message)
            );

            builder.setSmallIcon(
                context.getApplicationInfo().icon
            );

            builder.setAutoCancel(true);

            builder.setPriority(
                Notification.PRIORITY_DEFAULT
            );

            // App খোলার PendingIntent
            if (pendingIntent != null) {

                builder.setContentIntent(pendingIntent);
            }

            // Notification দেখানো
            notificationManager.notify(
                notificationId,
                builder.build()
            );

            // Event পাঠানো
            NotificationShown(notificationId);

        } catch (SecurityException e) {

            ErrorOccurred(
                "Notification permission denied"
            );

        } catch (Exception e) {

            ErrorOccurred(
                e.getMessage() == null
                    ? "Notification error"
                    : e.getMessage()
            );
        }
    }

    // ==================================
    // ৩. Order Notification
    // ==================================

    @SimpleFunction(
        description = "Show order status notification"
    )
    public void ShowOrderNotification(
        int notificationId,
        String orderId,
        String status
    ) {

        String title = "Bondhu Bazar Order Update";

        String message =
            "Order " + orderId + ": " + status;

        ShowNotification(
            notificationId,
            title,
            message
        );
    }

    // ==================================
    // ৪. Offer Notification
    // ==================================

    @SimpleFunction(
        description = "Show offer notification"
    )
    public void ShowOfferNotification(
        int notificationId,
        String offerTitle,
        String offerMessage
    ) {

        ShowNotification(
            notificationId,
            offerTitle,
            offerMessage
        );
    }

    // ==================================
    // ৫. Admin Message Notification
    // ==================================

    @SimpleFunction(
        description = "Show admin message"
    )
    public void ShowAdminMessage(
        int notificationId,
        String message
    ) {

        ShowNotification(
            notificationId,
            "Bondhu Bazar Message",
            message
        );
    }

    // ==================================
    // ৬. Notification বন্ধ করা
    // ==================================

    @SimpleFunction(
        description = "Cancel a notification"
    )
    public void CancelNotification(int notificationId) {

        notificationManager.cancel(notificationId);

        NotificationCancelled(notificationId);
    }

    // ==================================
    // ৭. সব Notification বন্ধ করা
    // ==================================

    @SimpleFunction(
        description = "Cancel all notifications"
    )
    public void CancelAllNotifications() {

        notificationManager.cancelAll();

        AllNotificationsCancelled();
    }

    // ==================================
    // ৮. Permission পরীক্ষা
    // ==================================

    @SimpleFunction(
        description = "Check notification permission"
    )
    public boolean HasNotificationPermission() {

        // Android 13-এর আগে এই Runtime Permission নেই
        if (Build.VERSION.SDK_INT < 33) {

            return true;
        }

        return context.checkSelfPermission(
            "android.permission.POST_NOTIFICATIONS"
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    // ==================================
    // ৯. Notification Shown Event
    // ==================================

    @SimpleEvent(
        description = "Triggered after notification is shown"
    )
    public void NotificationShown(int notificationId) {

        EventDispatcher.dispatchEvent(
            this,
            "NotificationShown",
            notificationId
        );
    }

    // ==================================
    // ১০. Notification Cancelled Event
    // ==================================

    @SimpleEvent(
        description = "Triggered when notification is cancelled"
    )
    public void NotificationCancelled(int notificationId) {

        EventDispatcher.dispatchEvent(
            this,
            "NotificationCancelled",
            notificationId
        );
    }

    // ==================================
    // ১১. All Notifications Cancelled
    // ==================================

    @SimpleEvent(
        description = "Triggered when all notifications are cancelled"
    )
    public void AllNotificationsCancelled() {

        EventDispatcher.dispatchEvent(
            this,
            "AllNotificationsCancelled"
        );
    }

    // ==================================
    // ১২. Error Event
    // ==================================

    @SimpleEvent(
        description = "Triggered when an error occurs"
    )
    public void ErrorOccurred(String message) {

        EventDispatcher.dispatchEvent(
            this,
            "ErrorOccurred",
            message
        );
    }
}
