package com.example.inventory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller                                   // CONTROLLER (returns view names, not JSON)
public class ItemController {

    private final ItemRepository repository;

    public ItemController(ItemRepository repository) { this.repository = repository; }

    @GetMapping("/")
    public String home() { return "redirect:/items"; }

    @GetMapping("/items")
    public String list(Model model) {
        model.addAttribute("items", repository.findAll());
        return "items";                                   // templates/items.html
    }

    @GetMapping("/items/new")
    public String newForm(Model model) {
        model.addAttribute("item", new Item());
        return "item-form";
    }

    @PostMapping("/items")
    public String save(@ModelAttribute Item item) {       // used for both create and update
        repository.save(item);
        return "redirect:/items";
    }

    @GetMapping("/items/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("item", repository.findById(id).orElseThrow());
        return "item-form";
    }

    @GetMapping("/items/delete/{id}")
    public String delete(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/items";
    }
}
