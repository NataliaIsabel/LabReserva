<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Dashboard"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<c:set var="d" value="${dashboard}"/>
<div class="cabecalho-pagina">
    <div>
        <h1>Dashboard</h1>
        <p class="sub">Semana de ${d.inicioSemana} a ${d.fimSemana}</p>
    </div>
    <form method="get" action="${ctx}/admin/dashboard" class="em-linha">
        <label>Outra semana <input type="date" name="data" value="${d.inicioSemana}"></label>
        <button class="botao pequeno" type="submit">Ver</button>
    </form>
</div>

<div class="indicadores">
    <div class="indicador"><span class="numero">${d.usuariosOnline}</span><span>usuário(s) on-line</span></div>
    <c:forEach var="s" items="${d.reservasPorStatus}">
        <div class="indicador status-${s.key}"><span class="numero">${s.value}</span><span>${s.key}</span></div>
    </c:forEach>
</div>

<div class="lado-a-lado">
    <section class="cartao">
        <h2>Ocupação da semana</h2>
        <p class="sub">Horas confirmadas sobre 80 h disponíveis (seg–sex, 07h–23h).</p>
        <c:forEach var="o" items="${d.ocupacaoSemana}">
            <div class="barra-rotulo"><c:out value="${o.codigo}"/> <span>${o.percentual}% · ${o.horasReservadas} h</span></div>
            <div class="barra"><div class="barra-cheia" style="width: ${o.percentual}%"></div></div>
        </c:forEach>
    </section>
    <section class="cartao">
        <h2>Mais usados</h2>
        <ol class="ranking">
            <c:forEach var="m" items="${d.laboratoriosMaisUsados}">
                <li><strong><c:out value="${m.codigo}"/></strong> <c:out value="${m.nome}"/> <span>${m.totalReservas} reservas</span></li>
            </c:forEach>
        </ol>
        <h2>Horário de maior procura</h2>
        <c:choose>
            <c:when test="${empty d.horarioMaiorProcura}"><p class="vazio">Sem reservas ainda.</p></c:when>
            <c:otherwise><p class="destaque">${d.horarioMaiorProcura.hora} <small>(${d.horarioMaiorProcura.totalReservas} pedidos)</small></p></c:otherwise>
        </c:choose>
    </section>
</div>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
