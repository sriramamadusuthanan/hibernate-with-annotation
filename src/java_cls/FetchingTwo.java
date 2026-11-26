package java_cls;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

//three common ways to read data.
//2. get all row by HQL 
public class FetchingTwo {

	public static void main(String[] args) {
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sfs = cfg.buildSessionFactory();
		Session se = sfs.openSession();
		
		//hql
		Query<Student> q = se.createQuery("from Student",Student.class);
		List<Student> list = q.list();
		for(Student s : list)
		{
			System.out.println(s.getId()+ " "+s.getName());
		}
		se.close();
		sfs.close();
	}

	
}
