package org.example.controller;

import org.example.service.TodoService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final TodoService todoService;
    private final UserService userService;

    @Autowired
    public AdminController(TodoService todoService, UserService userService) {
        this.todoService = todoService;
        this.userService = userService;
    }


    @GetMapping("/todos")
    public String listAllTodos(Model model){
        model.addAttribute("todos",todoService.getAllTodos());
        return "admin-todos";
    }
    @GetMapping("/delete/{id}")
    public String deleteTodo(@PathVariable("id") int id, Model model){
        try {
            todoService.deleteTodo(id);
            return "redirect:/admin/todos";
        }catch (Exception e){
            model.addAttribute("error","Failed to delete todo: " + e.getMessage());
            return "admin-todos";
        }
    }
    @GetMapping("/users")
    public String listAllUsers(Model model){
        model.addAttribute("users",userService.getAllUsers());
        return "admin-users";
    }


}
