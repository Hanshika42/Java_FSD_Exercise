package com.ridehailing.notification;
import java.util.Objects; import com.ridehailing.model.user.User;
public final class PushNotifier implements Notifier { private final NotificationLog log; public PushNotifier(NotificationLog log){this.log=Objects.requireNonNull(log);} public void notify(User u,RideEvent e,String m){if(handles(e))log.add(u,e,"PUSH: "+m);} }
