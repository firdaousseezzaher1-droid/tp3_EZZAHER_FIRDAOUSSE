
package ma.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.ProduitDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        ServletContext context = sce.getServletContext();

        ProduitDao dao = new ProduitDaoJdbc();

        context.setAttribute("produitDao", dao);
    }
}
