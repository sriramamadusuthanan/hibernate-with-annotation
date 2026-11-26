package java_cls;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Update {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sfs = cfg.buildSessionFactory();
		
		Session s = sfs.openSession();
		Transaction tx = s.beginTransaction();
		
		Student std = s.get(Student.class,2);
		
		if(std!=null)
		{
			std.setName("murugan");
			s.update(std);  //   // optional
			tx.commit();
			System.out.println("row updated");
		}else
		{
			tx.rollback(); //undoing everything done in the current transaction,
			System.out.print("no student with id");
		}
		
		s.close();
		sfs.close();
	}

}
