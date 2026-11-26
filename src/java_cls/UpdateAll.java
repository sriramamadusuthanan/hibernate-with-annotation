package java_cls;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class UpdateAll {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sfs = cfg.buildSessionFactory();
		
		Session s = sfs.openSession();
		Transaction tx = s.beginTransaction();
		
		int updated =s.createQuery("update Student set name= :n where id=:i")
				.setParameter("n", "ram")
				.setParameter("i", 3)
				.executeUpdate();
		System.out.println(updated);   // 1 if one row changed, 0 if no row matched
		
		s.close();
		sfs.close();
	}

}
