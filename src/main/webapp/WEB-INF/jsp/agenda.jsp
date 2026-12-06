<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Agenda"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<c:set var="lab" value="${agenda.laboratorio}"/>
<div class="cabecalho-pagina">
    <div>
        <h1><c:out value="${lab.codigo}"/> <span class="fino"><c:out value="${lab.nome}"/></span></h1>
        <p class="sub">Capacidade: ${lab.capacidade} · <c:out value="${lab.recursos}"/></p>
    </div>
    <form method="get" action="${ctx}/agenda" class="em-linha">
        <label>Laboratório
            <select name="lab" onchange="this.form.submit()">
                <c:forEach var="l" items="${laboratorios}">
                    <option value="${l.id}" ${l.id == lab.id ? 'selected' : ''}><c:out value="${l.codigo} - ${l.nome}"/></option>
                </c:forEach>
            </select>
        </label>
        <input type="hidden" name="semana" value="${agenda.inicioSemana}">
        <noscript><button class="botao" type="submit">Ver</button></noscript>
    </form>
</div>

<nav class="semanas">
    <a href="${ctx}/agenda?lab=${lab.id}&semana=${agenda.semanaAnterior}">&larr; Semana anterior</a>
    <strong>${agenda.inicioSemana} a ${agenda.fimSemana}</strong>
    <a href="${ctx}/agenda?lab=${lab.id}&semana=${agenda.proximaSemana}">Próxima semana &rarr;</a>
</nav>

<div class="rolagem">
<table class="grade">
    <thead>
    <tr>
        <th>Hora</th>
        <c:forEach var="d" items="${agenda.dias}"><th><c:out value="${d.rotulo}"/></th></c:forEach>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="linha" items="${agenda.linhas}">
        <tr>
            <th scope="row">${linha.hora}</th>
            <c:forEach var="cel" items="${linha.celulas}" varStatus="i">
                <c:choose>
                    <c:when test="${cel.estado == 'LIVRE'}">
                        <td class="livre"><a href="${ctx}/reservas/nova?laboratorioId=${lab.id}&data=${agenda.dias[i.index].data}&horaInicio=${linha.hora}" title="Reservar">+</a></td>
                    </c:when>
                    <c:otherwise>
                        <td class="${cel.estado == 'PENDENTE' ? 'pendente' : 'confirmada'} ${cel.minha ? 'minha' : ''}"><c:out value="${cel.texto}"/></td>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
        </tr>
    </c:forEach>
    </tbody>
</table>
</div>
<p class="legenda"><span class="chip livre">livre</span> <span class="chip pendente">pendente</span> <span class="chip confirmada">confirmada</span></p>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
