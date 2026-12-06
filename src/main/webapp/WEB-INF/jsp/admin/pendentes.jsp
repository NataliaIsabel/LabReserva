<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Pendentes"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Reservas pendentes</h1>
<c:choose>
    <c:when test="${empty reservas}">
        <p class="vazio">Nenhum pedido aguardando aprovação.</p>
    </c:when>
    <c:otherwise>
        <div class="rolagem">
        <table class="tabela">
            <thead><tr><th>#</th><th>Solicitante</th><th>Laboratório</th><th>Data</th><th>Horário</th><th>Part.</th><th>Finalidade</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${reservas}">
                <tr>
                    <td>${r.id}</td>
                    <td><c:out value="${r.usuarioNome}"/></td>
                    <td><c:out value="${r.laboratorioCodigo}"/></td>
                    <td>${r.dataExibicao}</td>
                    <td>${r.horaInicio}–${r.horaFim}</td>
                    <td>${r.participantes}</td>
                    <td><c:out value="${r.finalidade}"/></td>
                    <td class="acoes-linha">
                        <form method="post" action="${ctx}/admin/pendentes">
                            <input type="hidden" name="id" value="${r.id}">
                            <button name="acao" value="aprovar" class="botao pequeno">Aprovar</button>
                            <button name="acao" value="recusar" class="botao perigo pequeno">Recusar</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
