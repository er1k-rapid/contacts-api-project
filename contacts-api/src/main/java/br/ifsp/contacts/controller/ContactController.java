package br.ifsp.contacts.controller;

import br.ifsp.contacts.dto.ContactDTO;
import br.ifsp.contacts.model.Contact;
import br.ifsp.contacts.repository.ContactRepository;
import br.ifsp.contacts.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe responsável por mapear as rotas/endpoints relacionados
 * aos contatos. Cada método abaixo corresponde a uma operação
 * em nosso sistema.
 * * @RestController: Indica que esta classe é um controlador 
 * responsável por responder requisições REST.
 * @RequestMapping("/api/contacts"): Indica o caminho base.
 */
@RestController
@RequestMapping("/api/contacts")
@Validated
public class ContactController {

    @Autowired
    private ContactRepository contactRepository;

    @Operation(summary = "Lista todos os contatos com paginação e ordenação")
    @GetMapping
    public Page<ContactDTO> getAllContacts(@ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return contactRepository.findAll(pageable).map(this::convertToDTO);
    }

    @Operation(summary = "Busca um contato específico pelo ID")
    @GetMapping("/{id}") 
    public ContactDTO getContactById(@PathVariable Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        return convertToDTO(contact);
    }

    @Operation(summary = "Cria um novo contato")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactDTO createContact(@Valid @RequestBody ContactDTO contactDTO) {
        // Converte o DTO recebido para Entidade antes de salvar no banco
        Contact contact = convertToEntity(contactDTO);
        Contact savedContact = contactRepository.save(contact);
        
        // Retorna a entidade salva convertida de volta para DTO
        return convertToDTO(savedContact);
    }

    @Operation(summary = "Atualiza os dados completos de um contato")
    @PutMapping("/{id}")
    public ContactDTO updateContact(@PathVariable Long id, @Valid @RequestBody ContactDTO updatedContactDTO) {
        Contact existingContact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));

        existingContact.setNome(updatedContactDTO.getNome());
        existingContact.setEmail(updatedContactDTO.getEmail());
        existingContact.setTelefone(updatedContactDTO.getTelefone());
        
        // Nota: A linha 'setAddresses' foi removida pois agora o Address é gerenciado pela própria rota dele, 
        // e o DTO de Contato não carrega os endereços para evitar sobrecarga de dados.

        Contact savedContact = contactRepository.save(existingContact);
        return convertToDTO(savedContact);
    }

    @Operation(summary = "Atualiza parcialmente os dados de um contato")
    @PatchMapping("/{id}")
    public ContactDTO updateContactPartial(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));

        updates.forEach((key, value) -> {
            switch (key) {
                case "nome":
                    contact.setNome(value);
                    break;
                case "telefone":
                    contact.setTelefone(value);
                    break;
                case "email":
                    contact.setEmail(value);
                    break;
            }
        });

        Contact savedContact = contactRepository.save(contact);
        return convertToDTO(savedContact);
    }

    @Operation(summary = "Deleta um contato existente")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // É uma boa prática retornar 204 ao deletar com sucesso
    public void deleteContact(@PathVariable Long id) {
        // Verifica se existe antes de tentar deletar
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado: " + id));
        contactRepository.delete(contact);
    }

    @Operation(summary = "Pesquisa contatos pelo nome")
    @GetMapping("/search")
    public List<ContactDTO> searchContactsByName(@RequestParam String name) {
        // Busca a lista de entidades e a converte para uma lista de DTOs
        return contactRepository.findByNomeContainingIgnoreCase(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ==========================================
    // MÉTODOS AUXILIARES PARA CONVERSÃO (Entity <-> DTO)
    // ==========================================
    
    private ContactDTO convertToDTO(Contact contact) {
        return new ContactDTO(
            contact.getId(), 
            contact.getNome(), 
            contact.getEmail(), 
            contact.getTelefone()
        );
    }

    private Contact convertToEntity(ContactDTO dto) {
        return new Contact(
            dto.getNome(), 
            dto.getEmail(), 
            dto.getTelefone()
        );
    }
}