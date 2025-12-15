package org.example.controller;

import org.example.model.Todo;
import org.example.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;

@Controller
@RequestMapping()
public class TodoController {
    private final TodoService todoService;

    @Autowired
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/todos")
    public String listTodos(Model model) {
        try {
            model.addAttribute("todos", todoService.getTodosForCurrentUser());
            return "todos";

        } catch (Exception e) {
            model.addAttribute("error", "Error loading Todo list: " + e.getMessage());
            return "todos";
        }
    }

    @GetMapping("/new")
    public String CreateForm(Model model) {
        model.addAttribute("todo", new Todo());
        return "todo-create";
    }

    @PostMapping("/new")
    public String createTodo(@ModelAttribute("todo") Todo todo,
                             @RequestParam(value = "image", required = false)
                             MultipartFile image, Model model) {
        try {
            todoService.createTodo(todo, image);
            return "redirect:/todos";
        } catch (Exception e) {
            model.addAttribute("error", "Error while creating TODO:" + e.getMessage());
            return "todo-create";
        }

    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") int id, Model model) {
        try {
            Todo todo = todoService.findById(id);
            if (todo == null) {
                model.addAttribute("error", "Todo not found");
                return "redirect:/todos";
            }
            model.addAttribute("todo", todo);
            return "todo-edit";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading Todo edit page: " + e.getMessage());
            return "redirect:/todos";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateTodo(@PathVariable("id") int id, @ModelAttribute("todo") Todo todo,
                             @RequestParam(value = "image", required = false) MultipartFile image, Model model) {

        try {
            todo.setId(id);
            todoService.updateTodo(id, todo, image);
            return "redirect:/todos";
        } catch (IOException e) {
            model.addAttribute("error", "todo update error : " + e.getMessage());
            return "todo-edit";
        }

    }

    @GetMapping("/delete/{id}")
    public String deteTodo(@PathVariable("id") int id, Model model) {
        try {
            todoService.deleteTodo(id);
            return "redirect:/todos";
        } catch (Exception e) {
            model.addAttribute("error", "todo delete error : " + e.getMessage());
            return "todos";
        }
    }

    @GetMapping("/toggle/{id}")
    public String toggleCompleted(@PathVariable("id") int id, Model model) {
        try {
            todoService.toggleCompleted(id);
            return "redirect:/todos";
        } catch (Exception e) {
            model.addAttribute("error", "Error while changing Todo status: " + e.getMessage());
            return "todos";
        }
    }


    @GetMapping("/image/view/{id}")
    public ResponseEntity<Resource> viewImage(@PathVariable("id") int id) {
        try {
            Resource resource = todoService.downloadImage(id);

            String contentType = Files.probeContentType(resource.getFile().toPath());
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/image/download/{id}")
    public ResponseEntity<Resource> downloadImage(@PathVariable("id") int id) {
        try {
            Resource resource = todoService.downloadImage(id);
            String contentType = Files.probeContentType(resource.getFile().toPath());
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
