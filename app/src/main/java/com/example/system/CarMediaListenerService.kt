package com.example.system

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class CarMediaListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        CarMediaRegistry.notifyListenerStateChanged()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        CarMediaRegistry.notifyListenerStateChanged()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        CarMediaRegistry.notifyListenerStateChanged()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        CarMediaRegistry.notifyListenerStateChanged()
    }
}
