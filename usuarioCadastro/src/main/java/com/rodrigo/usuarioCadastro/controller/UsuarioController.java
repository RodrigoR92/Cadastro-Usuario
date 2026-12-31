package com.rodrigo.usuarioCadastro.controller;

import com.rodrigo.usuarioCadastro.business.UsuarioService;
import com.rodrigo.usuarioCadastro.business.ViaCepService;
import com.rodrigo.usuarioCadastro.business.dto.EnderecoDTO;
import com.rodrigo.usuarioCadastro.business.dto.TelefoneDTO;
import com.rodrigo.usuarioCadastro.business.dto.UsuarioDTO;
import com.rodrigo.usuarioCadastro.infrastructure.clients.ViaCepDTO;
import com.rodrigo.usuarioCadastro.infrastructure.security.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.rodrigo.usuarioCadastro.infrastructure.exception.dto.ErrorResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Cadastro de usuários")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME)
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final ViaCepService viaCepService;

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Cadastrar usuário", description = "Cria um novo usuário no sistema.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = UsuarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<UsuarioDTO> salvaUsuario(@RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(usuarioService.salvaUsuario(usuarioDTO));
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Autenticar usuário", description = "Valida as credenciais e retorna um token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<String> login(@RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(usuarioService.autenticarUsuario(usuarioDTO));
    }

    @GetMapping
    @Operation(summary = "Buscar usuário por e-mail")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado",
                    content = @Content(schema = @Schema(implementation = UsuarioDTO.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UsuarioDTO> buscaUsuarioPorEmail(
            @Parameter(description = "E-mail do usuário", required = true)
            @RequestParam("email") String email) {
        return ResponseEntity.ok(usuarioService.buscaUsuarioPorEmail(email));
    }

    @DeleteMapping("/{email}")
    @Operation(summary = "Excluir usuário por e-mail")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<Void> deletaUsuarioPorEmail(
            @Parameter(description = "E-mail do usuário", required = true)
            @PathVariable String email) {
        usuarioService.deletaUsuarioPorEmail(email);
        return ResponseEntity.ok().build();
    }

    @PutMapping
    @Operation(summary = "Atualizar dados do usuário")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados atualizados",
                    content = @Content(schema = @Schema(implementation = UsuarioDTO.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido ou ausente")
    })
    public ResponseEntity<UsuarioDTO> atualizaDadosUsuario(
            @RequestBody UsuarioDTO dto,
            @Parameter(description = "Token JWT no formato Bearer", required = true)
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(usuarioService.atualizaDadosUsuario(token, dto));
    }

    @PutMapping("/endereco")
    @Operation(summary = "Atualizar endereço")
    @ApiResponse(responseCode = "200", description = "Endereço atualizado",
            content = @Content(schema = @Schema(implementation = EnderecoDTO.class)))
    public ResponseEntity<EnderecoDTO> atualizaEndereco(
            @RequestBody EnderecoDTO dto,
            @Parameter(description = "ID do endereço", required = true) @RequestParam("id") Long id) {
        return ResponseEntity.ok(usuarioService.atualizaEndereco(id, dto));
    }

    @PutMapping("/telefone")
    @Operation(summary = "Atualizar telefone")
    @ApiResponse(responseCode = "200", description = "Telefone atualizado",
            content = @Content(schema = @Schema(implementation = TelefoneDTO.class)))
    public ResponseEntity<TelefoneDTO> atualizaTelefone(
            @RequestBody TelefoneDTO dto,
            @Parameter(description = "ID do telefone", required = true) @RequestParam("id") Long id) {
        return ResponseEntity.ok(usuarioService.atualizaTelefone(id, dto));
    }

    @PostMapping("/endereco")
    @Operation(summary = "Cadastrar endereço")
    @ApiResponse(responseCode = "200", description = "Endereço cadastrado",
            content = @Content(schema = @Schema(implementation = EnderecoDTO.class)))
    public ResponseEntity<EnderecoDTO> cadastraEndereco(
            @RequestBody EnderecoDTO enderecoDTO,
            @Parameter(description = "Token JWT no formato Bearer", required = true)
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(usuarioService.cadastraEndereco(token, enderecoDTO));
    }

    @PostMapping("/telefone")
    @Operation(summary = "Cadastrar telefone")
    @ApiResponse(responseCode = "200", description = "Telefone cadastrado",
            content = @Content(schema = @Schema(implementation = TelefoneDTO.class)))
    public ResponseEntity<TelefoneDTO> cadastraTelefone(
            @RequestBody TelefoneDTO telefoneDTO,
            @Parameter(description = "Token JWT no formato Bearer", required = true)
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(usuarioService.cadastraTelefone(token, telefoneDTO));
    }

    @GetMapping("/endereco/{cep}")
    @SecurityRequirements
    @Operation(summary = "Consultar endereço pelo CEP", description = "Consulta os dados de endereço públicos na API ViaCEP.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados do CEP encontrados",
                    content = @Content(schema = @Schema(implementation = ViaCepDTO.class))),
            @ApiResponse(responseCode = "404", description = "CEP não encontrado")
    })
    public ResponseEntity<ViaCepDTO> buscarDadosCep(
            @Parameter(description = "CEP com oito dígitos", example = "01001000", required = true)
            @PathVariable("cep") String cep) {
        return ResponseEntity.ok(viaCepService.buscaDadosEndereco(cep));
    }
}
