package com.ridehailing.notification;
import java.util.*;
import com.ridehailing.model.user.User;
public final class NotificationLog {
 public static final class Entry { private final String userId,message; private final RideEvent event; Entry(User u,RideEvent e,String m){userId=u.getId();event=e;message=m;} public String toString(){return userId+" | "+event+" | "+message;} }
 private final List<Entry> entries=new ArrayList<>(); public void add(User u,RideEvent e,String m){entries.add(new Entry(u,e,m));}
 public List<Entry> entries(){return Collections.unmodifiableList(entries);} public List<Entry> forUser(User u){return entries.stream().filter(x->x.userId.equals(u.getId())).toList();}
}
