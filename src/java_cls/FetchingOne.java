package java_cls;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

//three common ways to read data.
//1. get one row by id 
public class FetchingOne {

	public static void main(String[] args) {
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sfs = cfg.buildSessionFactory();
		Session se = sfs.openSession();
		
		Student st = se.get(Student.class, 2);
		
		if(st!=null)
		{
			System.out.println(st.getId()+ " "+st.getName());
			
		}else
		{
			System.out.println("No student with the id");

		}
		
		se.close();
		sfs.close();
	}

	
}
