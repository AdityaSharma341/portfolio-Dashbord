package com.aditya4.springbootproject2.controller;

import com.aditya4.springbootproject2.model.Admin;
import com.aditya4.springbootproject2.model.AdminDto;
import com.aditya4.springbootproject2.services.AdminRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminRepository repository;
    @GetMapping({"","/"})
    public String showAdmin(Model model)
    {
        List<Admin> lst=repository.findAll();
        System.out.println(lst.size());
        model.addAttribute("data",lst);
        return "admins/index";
    }
    @GetMapping("/addadmin")
    public String addAdmin(Model model)
    {
        AdminDto adto=new AdminDto();
        model.addAttribute("admindto",adto);
        return "admins/index2";
    }
    @PostMapping("/addadmin")
    public String saveAdmin(
            @Valid @ModelAttribute("admindto") AdminDto admindto,
            BindingResult result,
            Model model
    ) {

        if (admindto.getImageFile() == null || admindto.getImageFile().isEmpty()) {
            result.addError(new FieldError(
                    "admindto",
                    "imageFile",
                    "The image file is required"
            ));
        }

        if (result.hasErrors()) {
            model.addAttribute("admindto", admindto);
            return "admins/index2";
        }

        MultipartFile image = admindto.getImageFile();
        String uploadDir = "public/images/";
        String fname = System.currentTimeMillis() + "_" + image.getOriginalFilename();

        try {
            Path path = Paths.get(uploadDir);
            Files.createDirectories(path);

            try (InputStream is = image.getInputStream()) {
                Files.copy(is, path.resolve(fname), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Admin ad = new Admin();
        ad.setName(admindto.getName());
        ad.setAddress(admindto.getAddress());
        ad.setContact(admindto.getContact());
        ad.setEmail(admindto.getEmail());
        ad.setPhoto(fname);

        repository.save(ad);
        return "redirect:/admin";
    }

    @GetMapping("/updateadmin")
    public String ShowEditAdmin(@RequestParam String id,Model model)
    {
        System.out.println(id);
        try
        {
            Admin ad=repository.findById(id).get();
            model.addAttribute("data",ad);
            AdminDto adto=new AdminDto();
            adto.setName(ad.getName());
            adto.setAddress(ad.getAddress());
            adto.setContact(ad.getContact());
            adto.setEmail(ad.getEmail());
            model.addAttribute("admindto",adto);
        }
        catch (Exception e)
        {
            System.out.println(e.getStackTrace());
            return "redirect:/admin";
        }
        return "admins/EditAdmin";
    }
    @PostMapping("/updateadmin")
    public String updateAdmin(Model model,@RequestParam String id,
                              @Valid @ModelAttribute AdminDto adto,
                              BindingResult result)
    {
        System.out.println("The email="+id);
        try
        {
            Admin ad=repository.findById(id).get();
            model.addAttribute("data",ad);
            model.addAttribute("admindto",adto);
            if(result.hasErrors())
            {
                System.out.println(result.getFieldError().getDefaultMessage());
                System.out.println("Has error");
                return "admins/EditAdmin";
            }
            if(!adto.getImageFile().isEmpty())
            {
                System.out.println("Image present");
                String uploadDir="public/images";
                Path oldImagePath= Paths.get(uploadDir+ad.getPhoto());
                try{
                    Files.delete(oldImagePath);
                } catch (Exception e) {
                    System.out.println("Deleting image : "+e.getStackTrace());
                }
                MultipartFile image=adto.getImageFile();
                Date dt=new Date();
                String fname=dt.getTime()+"_"+image.getOriginalFilename();
                Path path=Paths.get(uploadDir);
                try(InputStream inputStream=image.getInputStream())
                {
                    Files.copy(inputStream,Paths.get(path+"/"+fname), StandardCopyOption.REPLACE_EXISTING);
                }

                ad.setName(adto.getName());
                ad.setAddress(adto.getAddress());
                ad.setContact(adto.getContact());
                ad.setEmail(adto.getEmail());
                ad.setPhoto(fname);
                repository.save(ad);
            }
            else {
                System.out.println("Image not uploaded");
            }
        }
        catch (Exception e)
        {
            System.out.println(e.getStackTrace());
            return "redirect:/admin";
        }
        return "redirect:/admin";
    }
    @GetMapping("/delete")
    public String deleteAdmin(@RequestParam String id){
        System.out.println("Email in deleteAdmin : "+id);
        try{
            Admin ad=repository.findById(id).get();
            //delete the image
            String uploadDir="public/images/";
            Path oldImagePath=Paths.get(uploadDir+ad.getPhoto());
            try{
                Files.delete(oldImagePath);
            } catch (Exception e) {
                System.out.println("Deleting image : "+e.getStackTrace());
            }
            //delete data from mysql table
            repository.delete(ad);
        } catch (Exception e) {
            System.out.println(e.getStackTrace());
        }
        return "redirect:/admin";
    }

}
