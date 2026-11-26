package java_cls;

import java.io.Serializable;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class MainConnection {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sf = cfg.buildSessionFactory();
		Session se = sf.openSession();
		
		Transaction tan = se.beginTransaction();
		//simple create a obj for student 
				Student std1 = new Student();
				std1.setId(1);
				std1.setName("Sriram");
				
				
				Serializable sz = se.save(std1);
				tan.commit();
				se.close();
				sf.close();
				
				System.out.println("row added");
	}

}
