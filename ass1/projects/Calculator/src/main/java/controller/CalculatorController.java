package controller;

import java.io.IOException;

import javax.servlet.RequestDispatcher;          // Tomcat 10+/Jakarta EE 9+: use jakarta.servlet.*
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import model.CalculatorModel;

// CONTROLLER: receives request -> talks to Model -> picks the View
@WebServlet("/calculate")
public class CalculatorController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        forward(req, resp);                       // just show the empty form
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String op = req.getParameter("operation");
        CalculatorModel model = new CalculatorModel();

        try {
            model.setNum1(Double.parseDouble(req.getParameter("num1")));
            model.setNum2(Double.parseDouble(req.getParameter("num2")));

            switch (op) {
                case "add":      model.add();      break;
                case "subtract": model.subtract(); break;
                case "multiply": model.multiply(); break;
                case "divide":   model.divide();   break;
                default: throw new IllegalArgumentException("Unknown operation");
            }
            req.setAttribute("result", model.getResult());
            req.setAttribute("num1", model.getNum1());
            req.setAttribute("num2", model.getNum2());
            req.setAttribute("operation", op);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please enter valid numbers");
        } catch (ArithmeticException | IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        forward(req, resp);
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        RequestDispatcher rd = req.getRequestDispatcher("/calculator.jsp");   // the VIEW
        rd.forward(req, resp);
    }
}
