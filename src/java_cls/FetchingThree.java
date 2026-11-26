package java_cls;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

//three common ways to read data.
//3.filter with condition
public class FetchingThree {

	public static void main(String[] args) {
		Configuration cfg = new Configuration();
		cfg.configure("hib.cfg.xml");
		
		SessionFactory sfs = cfg.buildSessionFactory();
		Session se = sfs.openSession();
		
		// same with help of HQl
		Query<Student> q = se.createQuery("from Student where name= :n",Student.class);
		q.setParameter("n", "Sriram");
		//No, q is not a list. q is the Query object. The list only appears 
		//when you call a method on it, and you choose which method:
		//Method	Returns	Use when
		//q.list()	List<Student> (can be empty, 1 row, or many)	you expect zero or more rows
		//q.uniqueResult()	a single Student, or null if no row	you expect at most one row
		//q.getSingleResult()	a single Student, throws NoResultException if none	you expect exactly one row
		List<Student> list = q.list();
		for(Student s : list)
		{
			System.out.println(s.getId()+ " "+s.getName());
		}
		
		
		se.close();
		sfs.close();
	}

	
}
