package br.ifsp.contacts.controller;

import br.ifsp.contacts.exception.ResourceNotFoundException;
import br.ifsp.contacts.model.Address;
import br.ifsp.contacts.model.Contact;
import br.ifsp.contacts.repository.AddressRepository;
import br.ifsp.contacts.repository.ContactRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts") 
public class AddressController {
    
    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private AddressRepository addressRepository;
    
  
    @GetMapping("/{id}/addresses")
    public List<Address> getAddressesByContact(@PathVariable Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        
        return contact.getAddresses();
    }
    
    @PostMapping("/{id}/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public Address createAddress(@PathVariable Long id, @RequestBody @Valid Address address) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        
        address.setContact(contact);
        return addressRepository.save(address);
    }
}