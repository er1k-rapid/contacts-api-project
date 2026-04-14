package br.ifsp.contacts.controller;

import br.ifsp.contacts.dto.AddressDTO;
import br.ifsp.contacts.exception.ResourceNotFoundException;
import br.ifsp.contacts.model.Address;
import br.ifsp.contacts.model.Contact;
import br.ifsp.contacts.repository.AddressRepository;
import br.ifsp.contacts.repository.ContactRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contacts")
public class AddressController {
    
    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private AddressRepository addressRepository;
    
    @Operation(summary = "Lista todos os endereços de um contato específico")
    @GetMapping("/{id}/addresses")
    public List<AddressDTO> getAddressesByContact(@PathVariable Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        
        // Converte a lista de entidades Address para uma lista de AddressDTO
        return contact.getAddresses().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Operation(summary = "Adiciona um novo endereço a um contato")
    @PostMapping("/{id}/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public AddressDTO createAddress(@PathVariable Long id, @RequestBody @Valid AddressDTO addressDTO) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        
        Address address = convertToEntity(addressDTO);
        address.setContact(contact);
        
        Address savedAddress = addressRepository.save(address);
        
        return convertToDTO(savedAddress);
    }

    // ==========================================
    // MÉTODOS AUXILIARES PARA CONVERSÃO (Entity <-> DTO)
    // ==========================================

    private AddressDTO convertToDTO(Address address) {
        return new AddressDTO(
            address.getId(),
            address.getRua(),
            address.getCidade(),
            address.getEstado(),
            address.getCep()
        );
    }

    private Address convertToEntity(AddressDTO dto) {
        Address address = new Address();
        // O ID é gerado automaticamente, não é preciso setar aqui no POST
        address.setRua(dto.getRua());
        address.setCidade(dto.getCidade());
        address.setEstado(dto.getEstado());
        address.setCep(dto.getCep());
        return address;
    }
}