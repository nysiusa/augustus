package net.augustus.notify;

import net.augustus.Augustus;
import net.augustus.modules.render.Notifications;
import net.augustus.utils.interfaces.MM;

public class GeneralNotifyManager implements MM {
    public static void addNotification(String content, NotificationType type) {
    	switch(mm.notifications.mode.getSelected().toLowerCase()) {
		   case "xenza": {
		       net.augustus.notify.xenza.NotificationsManager.addNotification(new net.augustus.notify.xenza.Notification(content, type));
		       break;
		   }
		   case "ryder": {
		       net.augustus.notify.ryder.NotificationsManager.addNotification(new net.augustus.notify.ryder.Notification(content, type));
		       break;
		   }
	   }
    }
}
