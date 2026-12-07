&lt;%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%&gt; &lt;%@ taglib
uri="http://java.sun.com/jsp/jstl/core" prefix="c" %&gt;
<link rel="stylesheet" />
<div>
    <h2>Gerenciamento de Veículos</h2> <a href="index.jsp">Voltar ao Início</a>
</div>
<div>
    <div>
        <h5>Cadastrar / Editar Veículo</h5>
    </div>
    <div> </div>
</div>
<div>
    <div>
        <h5>Veículos Cadastrados</h5>
    </div>
    <div>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Marca</th>
                    <th>Modelo</th>
                    <th>Placa</th>
                    <th>Ano</th>
                    <th>Diária</th>
                    <th>Ações</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>${v.id}</td>
                    <td>${v.marca}</td>
                    <td>${v.modelo}</td>
                    <td>${v.placa}</td>
                    <td>${v.ano}</td>
                    <td>R$ ${v.valorDiaria}</td>
                    <td> <a href="VeiculoController?acao=editar&amp;id=${v.id}">Editar</a> <a
                            href="VeiculoController?acao=excluir&amp;id=${v.id}">Excluir</a> </td>
                </tr>
            </tbody>
        </table>
    </div>
</div>