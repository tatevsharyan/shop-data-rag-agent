# Review search evaluation

Run on 2026-12-09 · 21 queries · top 10 results each · 42120 reviews indexed

| Metric | Meaning only | Hybrid (meaning + keywords) |
|---|---|---|
| **Precision@10** | 59% | **89%** |
| Precision@5 | 64% | 93% |
| Star agreement@10 | 88% | 89% |
| Time per query | 26 ms | 25 ms |

Relevance labels are Portuguese keyword patterns (`relevant` in `cases.json`), so they are approximate: a result marked ✗ can be a real miss or a synonym the pattern doesn't cover.
The hybrid mode searches with each case's `keywords` (a short translation, like Claude would pass). These overlap with the labels, which favours keyword search, so the per-case lists below matter more than the headline number.

| Case | Query | Keywords | P@10 meaning | P@10 hybrid | Stars meaning | Stars hybrid |
|---|---|---|---|---|---|---|
| late | delivery was very late | atrasad*, demor* | 100% | 100% | 70% | 90% |
| good_quality | excellent product quality | qualidade | 100% | 100% | 100% | 90% |
| not_as_pictured | the product looks different from the photo on the website | foto, anúncio | 100% | 100% | – | – |
| refund | I want my money back | dinheiro de volta, reembols* | 100% | 100% | 90% | 100% |
| recommend | I recommend this store | recomendo | 100% | 100% | 100% | 90% |
| poor_quality | poor quality, cheap material | baixa qualidade, qualidade ruim | 80% | 100% | 80% | 60% |
| early | arrived much earlier than expected | antes do prazo | 60% | 80% | 90% | 90% |
| good_value | good value for the money | custo benefício, preço | 70% | 90% | 90% | 90% |
| no_reply | the seller never answered my messages | sem resposta, não respond* | 30% | 60% | 90% | 90% |
| missing_items | only part of my order arrived, some items were missing | faltando, faltou | 50% | 80% | 80% | 80% |
| defective | the product does not work | não funciona | 70% | 100% | 90% | 100% |
| broken | product arrived broken | quebrad* | 60% | 100% | 80% | 90% |
| wrong_item | received a different product than I ordered | produto diferente, produto errado | 60% | 100% | 90% | 90% |
| fake | the product is fake, not original | falsificad*, não é original | 60% | 100% | 60% | 80% |
| tracking | the tracking information was never updated | rastreio, rastreamento | 40% | 80% | – | – |
| packaging | well packaged, arrived safely | bem embalado, embalagem | 20% | 70% | 100% | 90% |
| split_delivery | my items came in separate deliveries | entregas separadas, em partes | 20% | 70% | – | – |
| not_received | I never received my order | não recebi | 50% | 100% | 90% | 90% |
| size | the clothing size was wrong, too small | tamanho | 30% | 80% | – | – |
| invoice | I did not receive the invoice | nota fiscal | 10% | 60% | – | – |
| never_again | I will never buy from this store again | nunca mais | 30% | 100% | 100% | 100% |

## Per case

### broken: "product arrived broken"

**Meaning only** (P@10 60%)

1. ✗ 1★ `0.900` Produto entregue errado
2. ✓ 2★ `0.899` Produto veio quebrado
3. ✓ 1★ `0.897` Recebi o produto porém veio com a tela quebrada 
4. ✓ 1★ `0.897` o produto veio quebrado
5. ✓ 1★ `0.895` O produto chegou quebrado
6. ✗ 3★ `0.894` Produto veio errado
7. ✓ 1★ `0.891` O produto veio estragado
8. ✗ 1★ `0.890` O produto enteque veio Errado
9. ✓ 3★ `0.890` O produto chegou. Porem a embalagem estava aberta e em um dos braços da cadeira o encaixa do parafuso estava quebrado . Fora isso, o prazo d
10. ✗ 1★ `0.889` Produto com defeito, após contato com targaryen, aguardando envio de mensagem para troca do mesmo. 

**Hybrid, keywords: quebrad*** (P@10 100%)

1. ✓ 2★ `0.899` 🔑 Produto veio quebrado
2. ✓ 1★ `0.897` 🔑 o produto veio quebrado
3. ✓ 1★ `0.895` 🔑 O produto chegou quebrado
4. ✓ 1★ `0.889` 🔑 O produto chegou quebrado.
5. ✓ 1★ `0.882` 🔑 Produto quebrado
6. ✓ 1★ `0.897` 🔑 Recebi o produto porém veio com a tela quebrada 
7. ✓ 1★ `0.882` 🔑 ProdutO errado e quebrado
8. ✓ 3★ `0.883` 🔑 Produto com defeito | Produto veio quebrado
9. ✓ 1★ `0.877` 🔑 Produto avariado, quebrado
10. ✓ 1★ `0.877` 🔑 O produto estava quebrado.

### late: "delivery was very late"

**Meaning only** (P@10 100%)

1. ✓ 3★ `0.905` Tive atraso na entrega
2. ✓ 1★ `0.902` Pessimo muita demora na entrega 
3. ✓ 2★ `0.901` Demora demasiada na entrega
4. ✓ 5★ `0.900` tudo ok so atrasou a entrega 
5. ✓ 1★ `0.897` Muita demora na entrega
6. ✓ 1★ `0.895` Muita demora na entrega
7. ✓ 5★ `0.895` Muita demora na entrega
8. ✓ 2★ `0.892` Atraso na entrega
9. ✓ 1★ `0.890` Muita demora na entrega.
10. ✓ 1★ `0.889` Atraso na entrega.

**Hybrid, keywords: atrasad*, demor*** (P@10 100%)

1. ✓ 1★ `0.887` 🔑 A entrega esta atrasada.
2. ✓ 1★ `0.880` 🔑 Entrega super atrasada
3. ✓ 3★ `0.875` 🔑 Entrega atrasada
4. ✓ 1★ `0.875` 🔑 Entrega atrasada
5. ✓ 1★ `0.881` 🔑 Produto com entrega atrasada
6. ✓ 1★ `0.869` 🔑 Entrega atrasada.
7. ✓ 1★ `0.872` 🔑 entrega muito atrasada.
8. ✓ 1★ `0.866` 🔑 Entrega atrasada!
9. ✓ 1★ `0.867` 🔑 entrega atrasada,produto ainda não veio 
10. ✓ 1★ `0.886` 🔑 demora na entrega

### not_received: "I never received my order"

**Meaning only** (P@10 50%)

1. ✓ 1★ `0.907` Meu produto nao foi entregue. 
2. ✓ 1★ `0.899` Nao recebi meu produto
3. ✗ 1★ `0.894` NAO ENVIOU O MEU PEDIDO
4. ✗ 1★ `0.892` Nunca recebi meu produto
5. ✗ 1★ `0.891` ta demorando a entrega nao resebi minha compra ainda
6. ✗ 1★ `0.890` nunca tive problemas emrelaçao a entrega so que dessa vez nao me entregaram 
7. ✗ 1★ `0.887` Nao recebi e nao pedi o cancelamento 
8. ✓ 1★ `0.886` Ainda nao recebi meu produto
9. ✓ 2★ `0.885` ate o momento nao foi entregue meu pedido
10. ✓ 3★ `0.883` ainda nao recebi meu produto

**Hybrid, keywords: não recebi** (P@10 100%)

1. ✓ 1★ `0.875` 🔑 nao recebi | nao recebi minha compra
2. ✓ 1★ `0.876` 🔑 nao recebi mercadoria
3. ✓ 1★ `0.876` 🔑 Ainda nao recebi
4. ✓ 1★ `0.875` 🔑 nao recebi o produto
5. ✓ 1★ `0.873` 🔑 nao sei nao recebi
6. ✓ 1★ `0.907` Meu produto nao foi entregue. 
7. ✓ 1★ `0.828` 🔑 Não recebi | Não recebi
8. ✓ 5★ `0.828` 🔑 Não recebi | Não recebi
9. ✓ 1★ `0.899` Nao recebi meu produto
10. ✓ 2★ `0.831` 🔑 Não recebi | Não recebi

### wrong_item: "received a different product than I ordered"

**Meaning only** (P@10 60%)

1. ✓ 1★ `0.900` Produto enviado diferente do solicitado
2. ✗ 3★ `0.892` COLOQUEI COMO NÃO POIS SO VEIO UM PRODUTO E FICOU FALTANDO O OUTRO. NA AVALIAÇÃO CONSTA OS 2 PRODUTOS SENDO QUE SO RECEBI UM. ENTREI EM CONT
3. ✓ 1★ `0.892` Recebi o produto diferente do que foi adquirido e não consegui contato com a loja por nenhum meio . 
4. ✓ 1★ `0.889` Recebi o produto diferente do que comprei
5. ✓ 1★ `0.889` O produto chegou diferente do comprado
6. ✗ 1★ `0.889` Comprei um produto e recebi outro. Estou tentando contato com o fornecedor, porém até o momento não tive retorno. 
7. ✓ 1★ `0.888` PRODUTO DIFERENTE | A EMPRESA ENTREGOU OUTRO PRODUTO NADA A VER COM MEU PEDIDO EM FOTO NAO COMPRE
8. ✗ 1★ `0.887` Comprei o produto. Logo após, solicitei o cancelamento do pedido. No entanto, me enviaram o produto. Quero devolver e vocês estão me enrolan
9. ✗ 1★ `0.887` O produto não veio | Peço verificar junto a empresa e transportadora, pois até o momento meu pedido não foi entregue. Contando com o apoio d
10. ✓ 2★ `0.887` produto entregue totalmente diferente do comprado

**Hybrid, keywords: produto diferente, produto errado** (P@10 100%)

1. ✓ 1★ `0.889` 🔑 Recebi o produto diferente do que comprei
2. ✓ 1★ `0.880` 🔑 Recebi um produto diferente do anunciado
3. ✓ 2★ `0.881` 🔑 veio produto diferente da foto , modelo diferente 
4. ✓ 3★ `0.876` 🔑 PRODUTO DIFERENTE DO ANUNCIADO
5. ✓ 1★ `0.874` 🔑 produto diferente do anunciado
6. ✓ 1★ `0.876` 🔑 Recebi o produto diferente do qual eu comrprei.
7. ✓ 1★ `0.888` 🔑 PRODUTO DIFERENTE | A EMPRESA ENTREGOU OUTRO PRODUTO NADA A VER COM MEU PEDIDO EM FOTO NAO COMPRE
8. ✓ 1★ `0.878` 🔑 Recebi o produto diferente do que foi anunciado e comprado.
9. ✓ 1★ `0.881` 🔑 Produto Diferente | Foi enviado produto Diferente daquele do anúncio. Solicitei devolver o produto e receber o valor pago, porém ainda não t
10. ✓ 1★ `0.873` 🔑 Produto Diferente | O produto que recebi é diferente do produto anunciado.

### missing_items: "only part of my order arrived, some items were missing"

**Meaning only** (P@10 50%)

1. ✗ 1★ `0.877` Meu produto nao foi entregue. 
2. ✗ 2★ `0.871` Pedido atendido parcialmente. Comprei três produtos, mas somente um dos itens foi entregue .
3. ✓ 1★ `0.870` Meu pedido veio incompleto. Ficou faltando um item.
4. ✓ 1★ `0.870` Recebi parte dos ítens comprados, apenas 3 unidades do kit na cor pérola faltaram as 2 unidades do kit na cor preta. 
5. ✓ 2★ `0.868` Entrega incompleta | Comprei dois itens e recebi apenas um.
6. ✗ 1★ `0.868` O produto não veio | Peço verificar junto a empresa e transportadora, pois até o momento meu pedido não foi entregue. Contando com o apoio d
7. ✗ 3★ `0.867` Cadeira não chegou | Fiz a compra dos três itens, porém a cadeira até hoje não foi entregue, estou no aguardo de uma posição urgente! 
8. ✗ 1★ `0.867` ta demorando a entrega nao resebi minha compra ainda
9. ✓ 4★ `0.865` Entrega incompleta | Recebi parcialmente o pedido, veio as duas luminarias pendentes. Faltou o lustre aramado, entrei em contato aguardando 
10. ✓ 1★ `0.865` A Entrega veio faltando mercadoria. Só recebi metade do pedido. 

**Hybrid, keywords: faltando, faltou** (P@10 80%)

1. ✓ 1★ `0.860` 🔑 Recebi o produto incompleto, faltou 01 item!
2. ✓ 1★ `0.858` 🔑 Mercadoria feio faltando peças
3. ✓ 1★ `0.857` 🔑 Produto entregue faltando encomendas
4. ✓ 2★ `0.859` 🔑 Meu pedido chegou faltando um produto.
5. ✗ 1★ `0.877` Meu produto nao foi entregue. 
6. ✓ 5★ `0.816` 🔑 Foi entregue um e faltou um eu pedir 2 LNDF. Está faltando um.
7. ✓ 2★ `0.799` 🔑 Tamanho | Faltou tamanho na descrição, acho q veio faltando peças, pois é muito baixa
8. ✗ 2★ `0.871` Pedido atendido parcialmente. Comprei três produtos, mas somente um dos itens foi entregue .
9. ✓ 1★ `0.870` Meu pedido veio incompleto. Ficou faltando um item.
10. ✓ 3★ `0.836` 🔑 Recomendo | O produto muito bom, bonito , porém veio faltando cristais e fica faltando de um lado , mas espero que a loja enviei o que falto

### early: "arrived much earlier than expected"

**Meaning only** (P@10 60%)

1. ✗ 5★ `0.899` entrega antes do esperado 
2. ✗ 5★ `0.889` RECEBI MUITO ANTES DO PREVISTO
3. ✓ 5★ `0.888` Mercadoria bem embalada e chegou antes do prazo. 
4. ✓ 5★ `0.886` Produto chegou antes do prazo. 
5. ✓ 5★ `0.885` Produto recebido bem antes da data. 
6. ✗ 5★ `0.884` Produto chegou antes do previsto. Ótimo acabamento preço acessível, atendeu as expectativas com relação a treinamento .
7. ✗ 5★ `0.882` Chegou muito antes do previsto Muito bem embalado e seguro ?
8. ✓ 3★ `0.881` O brinquedo chegou bem antes do prazo. 
9. ✓ 5★ `0.881` Além de ser de qualidade chegou muito antes do prazo final. 
10. ✓ 5★ `0.881` entregou antes do prazo previsto, excelente entrega

**Hybrid, keywords: antes do prazo** (P@10 80%)

1. ✓ 5★ `0.844` 🔑 Antes do Prazo | Entregue antes do prazo. Perfeito!
2. ✗ 5★ `0.899` entrega antes do esperado 
3. ✗ 5★ `0.889` RECEBI MUITO ANTES DO PREVISTO
4. ✓ 3★ `0.860` 🔑 Entrega antes do prazo!! | Entrega antes do prazo!!
5. ✓ 5★ `0.888` Mercadoria bem embalada e chegou antes do prazo. 
6. ✓ 5★ `0.846` 🔑 Recebi antes do prazo | Recomendo , recebi antes do prazo
7. ✓ 5★ `0.886` Produto chegou antes do prazo. 
8. ✓ 5★ `0.802` 🔑 Antes do Prazo!
9. ✓ 5★ `0.885` Produto recebido bem antes da data. 
10. ✓ 4★ `0.816` 🔑 Antes do prazo.

### good_quality: "excellent product quality"

**Meaning only** (P@10 100%)

1. ✓ 5★ `0.901` Excelente produto. 
2. ✓ 5★ `0.895` Produto de qualidade excelente
3. ✓ 5★ `0.894` Excelente produto! 
4. ✓ 5★ `0.893` Produto de excelente qualidade
5. ✓ 5★ `0.892` Produto excelente
6. ✓ 5★ `0.892` Produto excelente
7. ✓ 5★ `0.892` Produto excelente
8. ✓ 5★ `0.892` Produto de excelente qualidade
9. ✓ 5★ `0.891` Produto excelente
10. ✓ 5★ `0.891` Produto excelente

**Hybrid, keywords: qualidade** (P@10 100%)

1. ✓ 5★ `0.890` 🔑 Excelente qualidade 
2. ✓ 5★ `0.889` 🔑 Excelente qualidade 
3. ✓ 4★ `0.881` 🔑 Qualidade excelente
4. ✓ 5★ `0.850` 🔑 qualidade.
5. ✓ 5★ `0.901` Excelente produto. 
6. ✓ 3★ `0.847` 🔑 Boa qualidade. | Produto de boa qualidade recomendo.
7. ✓ 5★ `0.895` Produto de qualidade excelente
8. ✓ 5★ `0.894` Excelente produto! 
9. ✓ 5★ `0.893` Produto de excelente qualidade
10. ✓ 5★ `0.862` 🔑 Excelente qualidade...

### poor_quality: "poor quality, cheap material"

**Meaning only** (P@10 80%)

1. ✓ 3★ `0.892` Material fraco | Produto frágil
2. ✓ 2★ `0.887` Material | Material de pessima qualidade...
3. ✓ 2★ `0.887` Qualidade baixa para o preço. 
4. ✓ 4★ `0.882` Material fraco
5. ✓ 1★ `0.882` Péssima qualidade do produto 
6. ✓ 1★ `0.880` Produto de péssima qualidade material muito ruin
7. ✓ 1★ `0.878` Produto de péssima qualidade
8. ✓ 1★ `0.878` Produto de péssima qualidade
9. ✗ 2★ `0.877` Produto mal acabado
10. ✗ 1★ `0.876` Material muito fraco

**Hybrid, keywords: baixa qualidade, qualidade ruim** (P@10 100%)

1. ✓ 3★ `0.874` 🔑 Produto com baixa qualidade.
2. ✓ 2★ `0.871` 🔑 Produto de muito baixa qualidade
3. ✓ 2★ `0.866` 🔑 Produtos de baixa qualidade.
4. ✓ 2★ `0.864` 🔑 Produto de baixa qualidade.
5. ✓ 3★ `0.866` 🔑 Produto de baixa qualidade. Esperava mais
6. ✓ 1★ `0.861` 🔑 Produto de baixa qualidade.
7. ✓ 1★ `0.869` 🔑 Produto de muito baixa qualidade. Não permita montagem. Péssimo projeto. Pessima execução. Quem é o fabricante de produto! Quero meu dinheir
8. ✓ 3★ `0.843` 🔑 qualidade ruim do produto
9. ✓ 3★ `0.892` Material fraco | Produto frágil
10. ✓ 1★ `0.859` 🔑 Produto não atende a especificação técnica. Atenção. Sou engenheiro eletricista. Produto de baixa qualidade.

### not_as_pictured: "the product looks different from the photo on the website"

**Meaning only** (P@10 100%)

1. ✓ 2★ `0.884` veio produto diferente da foto , modelo diferente 
2. ✓ 3★ `0.882` Produto diferente da foto | Bom dia. O produto que recebi é diferente do que a loja mostra como foto. Gostaria de devolver o mesmo e estorna
3. ✓ 1★ `0.878` A cor do produto no site é mais claro que o produto físico! Parece ter diferença no tipo de tecido!!
4. ✓ 1★ `0.874` Produto diferente da foto | Produto diferente da foto.
5. ✓ 4★ `0.873` Diferente da foto | Bom dia, o produto tem embalagem diferente da foto, mas confirmei com minha amiga e ela disse que era ele mesmo. Então p
6. ✓ 3★ `0.873` O produto é muito inferior ao que demonstra na foto. Parece as fotos do Mc Donald's. na foto um enorme lanche na mesa pequeno. lannister dev
7. ✓ 1★ `0.873` Na página do produto a foto mostra um produto original, com a maçã da apple. O produto chegou e não é um produto original.
8. ✓ 1★ `0.871` Decepção! | Produto muito inferior ao que aparece na foto de compra. 
9. ✓ 1★ `0.870` Produto com defeito | Produto da foto não era igual ao que recebi. Veio com defeito. Perdi dados ao transferir. Não consigo acessar micros. 
10. ✓ 2★ `0.869` Diferente | O produto está diferente da foto, deveriam colocar exatamente o que será enviado.

**Hybrid, keywords: foto, anúncio** (P@10 100%)

1. ✓ 1★ `0.874` 🔑 Produto diferente da foto | Produto diferente da foto.
2. ✓ 1★ `0.860` 🔑 Produto totalmente diferente da foto do anúncio. Material de péssima qualidade. Aguardando contato da empresa para devolução. Até agora nada
3. ✓ 2★ `0.853` 🔑 Foto enganosa | Foto muito diferente principalmente a graninha sintética muito rala...diferente da foto
4. ✓ 2★ `0.859` 🔑 O produto veio diferente do anuncio
5. ✓ 5★ `0.864` 🔑 Foto | O produto não foi exatamente conforme foto. Porém mesmo assim será utilizado para outro fim.
6. ✓ 2★ `0.884` veio produto diferente da foto , modelo diferente 
7. ✓ 1★ `0.843` 🔑 O produto entregue foi muito inferior ao da foto demonstrativa do anúncio. DEVOLVI
8. ✓ 1★ `0.837` 🔑 Insatisfeita | Não recebi o produto conforme a foto do anúncio, já solicitei a devolução e ainda aguardo resposta. Não fiquei satisfeita com
9. ✓ 3★ `0.882` Produto diferente da foto | Bom dia. O produto que recebi é diferente do que a loja mostra como foto. Gostaria de devolver o mesmo e estorna
10. ✓ 1★ `0.878` A cor do produto no site é mais claro que o produto físico! Parece ter diferença no tipo de tecido!!

### no_reply: "the seller never answered my messages"

**Meaning only** (P@10 30%)

1. ✗ 1★ `0.873` ta demorando a entrega nao resebi minha compra ainda
2. ✗ 5★ `0.866` sou cliente assíduo das Lojas lannister e nunca tive um problema com minhas compras. 
3. ✗ 1★ `0.864` Meu produto nao foi entregue. 
4. ✗ 1★ `0.860` Nao recebi meu produto
5. ✓ 1★ `0.858` Produto nao entregue | Péssimo parceiro da lannister! Nem satisfação ele dá. Quero meu dinheiro de volta. Estou aguardando. 
6. ✓ 1★ `0.857` Total descaso! Não respondeu nenhum de meus e-mails, não deu satisfação nenhuma a respeito! Péssimo vendedor!
7. ✗ 1★ `0.857` NAO ENVIOU O MEU PEDIDO
8. ✗ 1★ `0.856` NAO RECEBI MINHA COMPRA
9. ✓ 1★ `0.856` Produto não entregue dentro do prazo, e falta de posicionamento do produto. Onde o vendedor não soube me dizer o que houve com o produto. 
10. ✗ 1★ `0.855` Atraso na entrega nunca é bom sinal.

**Hybrid, keywords: sem resposta, não respond*** (P@10 60%)

1. ✓ 1★ `0.857` 🔑 Total descaso! Não respondeu nenhum de meus e-mails, não deu satisfação nenhuma a respeito! Péssimo vendedor!
2. ✓ 1★ `0.846` 🔑 Não sei como a lannister resolve usar o próprio nome pra vender produtos de um loja tão descompromissada com o cliente. Não respondem o meu 
3. ✗ 1★ `0.873` ta demorando a entrega nao resebi minha compra ainda
4. ✓ 1★ `0.829` 🔑 Produto não entregue , sem resposta !
5. ✓ 1★ `0.830` 🔑 produto atrasado sem resposta da loja
6. ✗ 5★ `0.866` sou cliente assíduo das Lojas lannister e nunca tive um problema com minhas compras. 
7. ✓ 1★ `0.843` 🔑 Desisti da compra enquanto o produto ainda estava na transportadora e a loja nao atende meu pedido. Nao respondem minha solicitacao de códig
8. ✓ 1★ `0.821` 🔑 Pedi reembolso e sem resposta até momento
9. ✗ 1★ `0.864` Meu produto nao foi entregue. 
10. ✗ 1★ `0.860` Nao recebi meu produto

### refund: "I want my money back"

**Meaning only** (P@10 100%)

1. ✓ 1★ `0.912` Eu quero meu dinheiro de volta
2. ✓ 1★ `0.911` Quero meu dinheiro de volta
3. ✓ 1★ `0.910` Quero meu dinheiro de volta
4. ✓ 1★ `0.909` Quero meu dinheiro de volta
5. ✓ 1★ `0.908` Quero meu dinheiro de volta
6. ✓ 1★ `0.905` Quero meu dinheiro de volta.
7. ✓ 5★ `0.905` Espero q retornem o meu dinheiro
8. ✓ 1★ `0.887` Pessima escolha quero meu dinheiro de volta. 
9. ✓ 1★ `0.886` Quero reembolso
10. ✓ 1★ `0.886` Quero reembolso

**Hybrid, keywords: dinheiro de volta, reembols*** (P@10 100%)

1. ✓ 1★ `0.886` 🔑 Quero reembolso
2. ✓ 1★ `0.886` 🔑 Quero reembolso
3. ✓ 1★ `0.911` 🔑 Quero meu dinheiro de volta
4. ✓ 1★ `0.909` 🔑 Quero meu dinheiro de volta
5. ✓ 1★ `0.910` 🔑 Quero meu dinheiro de volta
6. ✓ 1★ `0.880` 🔑 Solicitarei reembolso do dinheito
7. ✓ 1★ `0.905` 🔑 Quero meu dinheiro de volta.
8. ✓ 1★ `0.912` 🔑 Eu quero meu dinheiro de volta
9. ✓ 1★ `0.908` 🔑 Quero meu dinheiro de volta
10. ✓ 1★ `0.887` 🔑 Pessima escolha quero meu dinheiro de volta. 

### size: "the clothing size was wrong, too small"

**Meaning only** (P@10 30%)

1. ✗ 1★ `0.873` Película de tamaño MUITO menor que a tela, sequer cobre a parte escura da tela, torta, além de passar raiva de receber um produto de de péss
2. ✗ 1★ `0.867` Veio produto errado | Loja mal organizada 
3. ✗ 1★ `0.865` Produto veio errado | Comprei o kit de 3 peças, cobre leito com capa de travesseiro, só recebi o cobertor e na cor errada. 
4. ✓ 1★ `0.862` Ruim, produto incorreto | O produto veio com tamanho diferente do solicitado, ou seja, tamanho 56 no lugar do 38. A empresa está demorando m
5. ✗ 1★ `0.861` Produto com defeito! | O lençol veio com um furo! 
6. ✗ 1★ `0.861` Todos os tapetes estavam com as medidas errada.Comprei passadeiras com a medida 2.00 × 0.80,mas veio 1.90 × 0.76. Todos com as medidas errad
7. ✓ 1★ `0.861` Tamanho e quantidade erra | Eu pedí um tamanho e quantidade, porém veio tudo diferente. Agora tenho que fazer a devolução e aguardar mais um
8. ✓ 1★ `0.860` Não fiquei satisfeito | O relógio entregue foi um modelo feminino e não unissex como consta na propaganda. É muito pequeno. No site aparenta
9. ✗ 2★ `0.859` A capa veio a certa mas a película protetora veio errada 
10. ✗ 1★ `0.856` O produto não veio correto , tá errado em produto e em peso

**Hybrid, keywords: tamanho** (P@10 80%)

1. ✓ 3★ `0.851` 🔑 Tamanho menor que pensava.
2. ✓ 3★ `0.847` 🔑 Tamanho da capa | A capa ficou enorme no colchão de berço tamanho padrão, não gostei
3. ✓ 1★ `0.861` 🔑 Tamanho e quantidade erra | Eu pedí um tamanho e quantidade, porém veio tudo diferente. Agora tenho que fazer a devolução e aguardar mais um
4. ✓ 2★ `0.850` 🔑 Ola Minha reclamacao por enquanto o tamanho do relogio Achei muito pequeno 
5. ✓ 2★ `0.850` 🔑 Tamanho fora de padrão | O produto veio conforme solicitado, porém não serviu, por ser muito menor do que os tamanhos padronizados. Preciso 
6. ✓ 4★ `0.844` 🔑 Bom. | Sobre o tamanho mais específico. Faltou algumas peças.
7. ✗ 1★ `0.873` Película de tamaño MUITO menor que a tela, sequer cobre a parte escura da tela, torta, além de passar raiva de receber um produto de de péss
8. ✓ 4★ `0.832` 🔑 Tamanho do Produto | O tamanho poderia ser um pouco maior pelas referências que aparecem de tamanho.
9. ✓ 1★ `0.816` 🔑 Comprei a camisa tamanho 6 e foi enviado no tamanho 7
10. ✗ 1★ `0.867` Veio produto errado | Loja mal organizada 

### fake: "the product is fake, not original"

**Meaning only** (P@10 60%)

1. ✗ 2★ `0.899` PRODUTO NAO ESTA CORRETO
2. ✓ 1★ `0.885` produto nao e original
3. ✓ 1★ `0.881` A propaganda desse produto é falsa! A chapinha não é a original, é uma réplica. Estou aguardando a resposta para obter meu dinheiro de volta
4. ✓ 1★ `0.881` O produto eh falsificado. Não eh o anunciado. 
5. ✗ 5★ `0.881` MUITO BOM PRODUTO CHEGOU NO PRAZO.
6. ✓ 1★ `0.880` . O produto nao vem na embalagem origiaal e simplismente foi colocado uma gota de uma base qualquer em um tubinho de plastico que nao é a or
7. ✗ 1★ `0.878` o produto é falso, ridiculo!
8. ✓ 4★ `0.877` Sobre o produto tem dúvidas se e original 
9. ✓ 3★ `0.877` O produto não é original. Não é uma Tom Dixon como diz o anúncio. E o fio não é apropriado para pendentes.
10. ✗ 4★ `0.877` Produto ok 

**Hybrid, keywords: falsificad*, não é original** (P@10 100%)

1. ✓ 1★ `0.885` 🔑 produto nao e original
2. ✓ 3★ `0.876` 🔑 Produto nao é original.
3. ✓ 1★ `0.881` 🔑 O produto eh falsificado. Não eh o anunciado. 
4. ✓ 1★ `0.870` 🔑 Produto Falsificado sem selo
5. ✓ 1★ `0.868` 🔑 O produto é falsificado.
6. ✓ 1★ `0.864` 🔑 O remédio não é Original
7. ✓ 1★ `0.868` 🔑 Não é original | O produto é bom, porem é vendido como se fosse da Sony (original) mas na verdade não é original e sim uma réplica.
8. ✓ 3★ `0.877` 🔑 O produto não é original. Não é uma Tom Dixon como diz o anúncio. E o fio não é apropriado para pendentes.
9. ✓ 1★ `0.868` 🔑 Este produto não é original. Não foi especificado que este produto não é original e que qualidade inferior. Não vale o preço pago anunciado.
10. ✓ 1★ `0.862` 🔑 Qualidade ruim, produto não é original.

### packaging: "well packaged, arrived safely"

**Meaning only** (P@10 20%)

1. ✗ 4★ `0.895` Compra segura, entrega feita corretamente
2. ✓ 5★ `0.888` Compra tranquila.sem problemas, entregue no prazo e bem embalado. 
3. ✗ 4★ `0.887` Produto entregue corretamente. 
4. ✗ 5★ `0.885` Produto excelente entregue conforme combinado
5. ✗ 5★ `0.884` Rápido e eficiente na entrega
6. ✗ 5★ `0.884` Loja confiavel | Entrega rápida e acertada. 
7. ✗ 4★ `0.883` bom | recebi sem problemas 
8. ✗ 5★ `0.883` Produto excelente e entrega super rápida. 
9. ✗ 5★ `0.883` EXCELENTE PRODUTO E ENTREGA
10. ✓ 5★ `0.882` Chegou muito antes do previsto Muito bem embalado e seguro ?

**Hybrid, keywords: bem embalado, embalagem** (P@10 70%)

1. ✓ 5★ `0.880` 🔑 Produto bem embalado, chegou corretamente.
2. ✓ 4★ `0.878` 🔑 Recebi o produto bem embalado 
3. ✓ 5★ `0.871` 🔑 entregue bem embalado
4. ✗ 4★ `0.895` Compra segura, entrega feita corretamente
5. ✓ 5★ `0.829` 🔑 Entregou antes do prazo, bem embalado e ainda com embalagem reciclada, mostrando preocupação com meio ambiente.
6. ✓ 5★ `0.852` 🔑 Recomendo | Produto muito bem embalado, sem nenhum dano à embalagem, rapidez de entrega, demonstrando muito profissionalismo. Gostei!!!
7. ✓ 5★ `0.888` Compra tranquila.sem problemas, entregue no prazo e bem embalado. 
8. ✗ 4★ `0.887` Produto entregue corretamente. 
9. ✓ 3★ `0.852` 🔑 Embalagem | Produto de boa qualidade , entrega rápida, infelizmente não foi bem embalado e chegou com um produto quebrado !
10. ✗ 5★ `0.885` Produto excelente entregue conforme combinado

### recommend: "I recommend this store"

**Meaning only** (P@10 100%)

1. ✓ 5★ `0.912` euu recomendo esta loja 
2. ✓ 5★ `0.889` Ótima loja recomendo
3. ✓ 5★ `0.888` excelente loja recomendo
4. ✓ 5★ `0.887` Adoro compra nessa loja super recomendo
5. ✓ 5★ `0.887` Ótima loja realmente recomendo
6. ✓ 5★ `0.886` Ótima loja eu recomendo
7. ✓ 5★ `0.886` sim eu recomendo esta loja,
8. ✓ 5★ `0.885` Eu recomendo , ótima compra
9. ✓ 5★ `0.882` Recomendo a todos que comprem nessa loja 
10. ✓ 5★ `0.881` Loja excelente, recomendo.

**Hybrid, keywords: recomendo** (P@10 100%)

1. ✓ 5★ `0.912` euu recomendo esta loja 
2. ✓ 5★ `0.828` 🔑 Recomendo | Recomendo
3. ✓ 5★ `0.826` 🔑 recomendo | recomendo
4. ✓ 5★ `0.889` Ótima loja recomendo
5. ✓ 3★ `0.828` 🔑 Recomendo | Recomendo
6. ✓ 5★ `0.888` excelente loja recomendo
7. ✓ 4★ `0.829` 🔑 recomendo | recomendo
8. ✓ 5★ `0.887` Adoro compra nessa loja super recomendo
9. ✓ 5★ `0.887` Ótima loja realmente recomendo
10. ✓ 5★ `0.824` 🔑 Recomendo. | Recomendo.

### never_again: "I will never buy from this store again"

**Meaning only** (P@10 30%)

1. ✗ 2★ `0.883` demorou muuuuito essa compra
2. ✗ 1★ `0.878` ta demorando a entrega nao resebi minha compra ainda
3. ✗ 1★ `0.875` Produto nao entregue | Péssimo parceiro da lannister! Nem satisfação ele dá. Quero meu dinheiro de volta. Estou aguardando. 
4. ✓ 1★ `0.871` Pessimo | Nunca mais vou comprar pelas lojas lannister
5. ✗ 1★ `0.871` Meu produto nao foi entregue. 
6. ✗ 1★ `0.870` Recebi o produto diferente do que foi adquirido e não consegui contato com a loja por nenhum meio . 
7. ✓ 1★ `0.870` Comprei e não recebi a encomenda. E o pior não estou sendo informada do porquê de não ter recebido o produto ainda. Péssimo atendimento. Não
8. ✓ 1★ `0.869` Não compraria em momento algum novamente nessa loja . Confiei e comprei o produto que eu conheço, marca que eu conheço e veio algo totalment
9. ✗ 1★ `0.868` Comprei o produto e até agora não me entregaram, nem me deram qualquer tipo de satisfação. 
10. ✗ 1★ `0.868` Comprei um produto e recebi outro. Estou tentando contato com o fornecedor, porém até o momento não tive retorno. 

**Hybrid, keywords: nunca mais** (P@10 100%)

1. ✓ 1★ `0.871` 🔑 Pessimo | Nunca mais vou comprar pelas lojas lannister
2. ✓ 1★ `0.865` 🔑 Paguei e não recebi | Essa loja nunca mais
3. ✓ 1★ `0.867` 🔑 Foi a primeira é última vez que compro desta empresa,. Nunca mais, 
4. ✓ 1★ `0.861` 🔑 Uma palhaçada. Nunca mais compro nessa loja
5. ✓ 1★ `0.867` 🔑 Eu cancelei o pedido e não teve reembolso do meu dinheiro no meu cartão . Pessimo .. nunca mais compro nessa loja !
6. ✓ 1★ `0.855` 🔑 nunca mais !!! | não entregou a mercadoria !!! 
7. ✓ 1★ `0.857` 🔑 Zero | Nunca mais comprarei a essa empresa . E as lannister também perderam um cliente.
8. ✓ 1★ `0.854` 🔑 ESPERO NUNCA MAIS COMPRAR E TER QUE RESPONDER ESSE TIPO DE AVALIAÇÃO
9. ✓ 1★ `0.856` 🔑 Entrega | Péssimo atendimento. Nao me deram nem explicações para este 1 MÊS de atraso. Nunca mais faço compras pela lannister.
10. ✓ 1★ `0.856` 🔑 NO SITE MOSTRA UM PRODUTO E ENTRAGA OUTRO E NÃO ACEITA QUE ESTÁ ERRADO. NUNCA MAIS COMPRO DAS lannister

### defective: "the product does not work"

**Meaning only** (P@10 70%)

1. ✓ 1★ `0.926` PRODUTO NÃO FUNCIONA
2. ✓ 1★ `0.921` produto não funciona
3. ✓ 2★ `0.918` Produto não funciona
4. ✓ 1★ `0.909` produto entregue nao funciona
5. ✓ 5★ `0.908` O produto não funcionou
6. ✓ 1★ `0.908` produto não funciona bem
7. ✗ 1★ `0.905` 1 | O produto não veio funcionando
8. ✗ 1★ `0.902` O produto não está funcionando.
9. ✗ 1★ `0.902` PRODUTO NÃO CHEGOU
10. ✓ 1★ `0.902` O produto não funciona | Apesar de apresentar a descrição correta o produto não funciona, tempo e dinheiro perdido 

**Hybrid, keywords: não funciona** (P@10 100%)

1. ✓ 1★ `0.926` 🔑 PRODUTO NÃO FUNCIONA
2. ✓ 1★ `0.921` 🔑 produto não funciona
3. ✓ 2★ `0.918` 🔑 Produto não funciona
4. ✓ 1★ `0.909` 🔑 produto entregue nao funciona
5. ✓ 1★ `0.908` 🔑 produto não funciona bem
6. ✓ 1★ `0.897` 🔑 Produto não funciona | Produto não funciona.
7. ✓ 1★ `0.899` 🔑 O produto não funciona.
8. ✓ 1★ `0.902` 🔑 O produto não funciona | Apesar de apresentar a descrição correta o produto não funciona, tempo e dinheiro perdido 
9. ✓ 1★ `0.885` 🔑 Não funciona
10. ✓ 1★ `0.888` 🔑 Produto não funciona. | Produto não funciona aparentemente o produto não é original.

### tracking: "the tracking information was never updated"

**Meaning only** (P@10 40%)

1. ✓ 1★ `0.855` Já se passaram mais de 20 dias da última atualização e não houve qualquer contato para informar o motivo do atraso ou uma nova previsão de e
2. ✗ 3★ `0.849` NAO RECOMENDARIA A targaryen POREM A AMERICANA, CONTINUO INDICANDO
3. ✗ 1★ `0.847` Atraso na entrega nunca é bom sinal.
4. ✗ 3★ `0.844` Ainda não recebi esta atrasado nunca aconteceu isso sempre como ,chega antes ou no prazo. 
5. ✓ 1★ `0.842` Pelo código de rastreio que foi disponibilizado pra mim diz nem chegou na unidade do Correios do meu município Já passou do prazo de entrega
6. ✗ 2★ `0.842` o cartucho nao esta funcionando 
7. ✓ 1★ `0.839` Boa noite, não recebi o produto. Correios nunca atualizou o código de rastreio e nem uma posição da loja até o momento.
8. ✗ 1★ `0.837` Produto nao entregue ate 2 dias apos o prazo. Ausência de informacoes sobre o ocorrido. 
9. ✗ 1★ `0.836` NO SITE MOSTRA UM PRODUTO E ENTRAGA OUTRO E NÃO ACEITA QUE ESTÁ ERRADO. NUNCA MAIS COMPRO DAS lannister
10. ✓ 3★ `0.835` O envio ocorreu rapidamente, porém, ainda não recebi o produto. Está parado desde 25|02|2018 nos Correios. E não sei ao certo a localização.

**Hybrid, keywords: rastreio, rastreamento** (P@10 80%)

1. ✓ 1★ `0.827` 🔑 Produto nao entregue no prazo. Dificuldade de rastreio
2. ✓ 1★ `0.839` 🔑 Boa noite, não recebi o produto. Correios nunca atualizou o código de rastreio e nem uma posição da loja até o momento.
3. ✓ 1★ `0.842` 🔑 Pelo código de rastreio que foi disponibilizado pra mim diz nem chegou na unidade do Correios do meu município Já passou do prazo de entrega
4. ✓ 1★ `0.831` 🔑 Não me deram nenhuma satisfação,no rastreamento parou em São Gonçalo e não foi mais adiante. 
5. ✓ 1★ `0.826` 🔑 produto entregue pelos correios que não atualizou status de rastreamento e nem entregou produto
6. ✓ 5★ `0.777` 🔑 Acho que deveriam melhorar o rastreio.blz
7. ✓ 1★ `0.855` Já se passaram mais de 20 dias da última atualização e não houve qualquer contato para informar o motivo do atraso ou uma nova previsão de e
8. ✓ 2★ `0.798` 🔑 Rastreio falho,produto ficou parado na postagem.
9. ✗ 3★ `0.849` NAO RECOMENDARIA A targaryen POREM A AMERICANA, CONTINUO INDICANDO
10. ✗ 1★ `0.847` Atraso na entrega nunca é bom sinal.

### invoice: "I did not receive the invoice"

**Meaning only** (P@10 10%)

1. ✗ 1★ `0.902` NAO ENVIOU O MEU PEDIDO
2. ✗ 1★ `0.902` Meu produto nao foi entregue. 
3. ✗ 1★ `0.888` Nao recebi e nao pedi o cancelamento 
4. ✗ 1★ `0.886` Nao recebi meu produto
5. ✓ 1★ `0.884` Nao forneceram a nota fiscal n recomendo
6. ✗ 1★ `0.884` Nao recebi a entrega
7. ✗ 1★ `0.883` nao recebi meu produto ate agora
8. ✗ 1★ `0.881` nao recebi produto | pessimo
9. ✗ 1★ `0.880` nao recebi mercadoria
10. ✗ 2★ `0.880` Ainda nao recebi meu produt

**Hybrid, keywords: nota fiscal** (P@10 60%)

1. ✓ 1★ `0.884` 🔑 Nao forneceram a nota fiscal n recomendo
2. ✓ 4★ `0.869` 🔑 NÃO VEIO A NOTA FISCAL
3. ✗ 1★ `0.902` NAO ENVIOU O MEU PEDIDO
4. ✓ 2★ `0.843` 🔑 Preciso da nota fiscal
5. ✗ 1★ `0.902` Meu produto nao foi entregue. 
6. ✓ 4★ `0.857` 🔑 Faltou a nota fiscal
7. ✗ 1★ `0.888` Nao recebi e nao pedi o cancelamento 
8. ✓ 4★ `0.850` 🔑 Não veio a nota fiscal
9. ✗ 1★ `0.886` Nao recebi meu produto
10. ✓ 3★ `0.840` 🔑 A nota fiscal não veio.

### split_delivery: "my items came in separate deliveries"

**Meaning only** (P@10 20%)

1. ✓ 5★ `0.874` O unico detalhe e q co.prei 2 iguais e veio em duas caixas separadas e poderia ter vi do em 1 caixa e diminuir o valor do frete so esse deta
2. ✓ 2★ `0.869` mercadorias meio confusas comprei 2 itens do mesmo produto vieram em entregas separadas o segundo demorou uma semana a mais pra chegar
3. ✗ 5★ `0.866` Produto e entrega conforme combinado. 
4. ✗ 5★ `0.866` Amei a loja cumprem a entrega
5. ✗ 1★ `0.864` Paguei frete em vão | Paguei frete para que o produto fosse entregue e tive que retirar na agência do Correio! 
6. ✗ 3★ `0.863` meu produto vei quebrado a tampa na parte de trais
7. ✗ 2★ `0.863` eu fiz a compra da cadeira porem recebi outro produto que não corresponde ao meu pedido. exijo o cancelamento e a devolução do meu dinheiro.
8. ✗ 5★ `0.862` OTIMO PRODUTO , ENTREGUE DENTRO DO PRAZO
9. ✗ 5★ `0.861` Apesar do atraso da greve dos correios, meu produto foi entregue bem antes do prazo. Satisfeita com minha compra e qualidade do produto. 
10. ✗ 2★ `0.861` demorou muuuuito essa compra

**Hybrid, keywords: entregas separadas, em partes** (P@10 70%)

1. ✓ 2★ `0.869` 🔑 mercadorias meio confusas comprei 2 itens do mesmo produto vieram em entregas separadas o segundo demorou uma semana a mais pra chegar
2. ✓ 3★ `0.857` 🔑 Eu recebi o produto em partes , recebi so um kit ,esta faltando o outro. Att Marco
3. ✓ 5★ `0.874` O unico detalhe e q co.prei 2 iguais e veio em duas caixas separadas e poderia ter vi do em 1 caixa e diminuir o valor do frete so esse deta
4. ✓ 3★ `0.829` 🔑 parcial | Entregas separadas...ainda não chegou todo o pedido
5. ✓ 3★ `0.823` 🔑 O produto foi entregue em partes, pois comprei 2 unidades e só recebi 1.
6. ✗ 5★ `0.866` Produto e entrega conforme combinado. 
7. ✗ 5★ `0.866` Amei a loja cumprem a entrega
8. ✓ 1★ `0.824` 🔑 Em partes | Sou cliente há anos, porém sempre há divergências e problemas na entrega, consta como produto entregue, porém foi entregue apena
9. ✗ 1★ `0.864` Paguei frete em vão | Paguei frete para que o produto fosse entregue e tive que retirar na agência do Correio! 
10. ✓ 1★ `0.827` 🔑 Erro de entrega | Comprei 2 relógios e recebi somente 1. Assinei a entrega porque imaginei que viriam em duas entregas separadas, porém quan

### good_value: "good value for the money"

**Meaning only** (P@10 70%)

1. ✓ 2★ `0.902` Pelo valor tá bom
2. ✓ 4★ `0.885` Pelo valor vale super a pena.
3. ✗ 4★ `0.883` Bom é eficiente na entrega
4. ✓ 4★ `0.883` Custo beneficio excelente.
5. ✓ 4★ `0.881` Bom produto | Bom produto vale pelo valor 
6. ✗ 5★ `0.874` Valeu apena comprar.
7. ✓ 5★ `0.873` Ótimo custo benefício
8. ✓ 5★ `0.873` O esperado pelo valor
9. ✓ 4★ `0.873` Pelo valor a mochila é boa
10. ✗ 5★ `0.872` excelente 

**Hybrid, keywords: custo benefício, preço** (P@10 90%)

1. ✓ 5★ `0.873` 🔑 Ótimo custo benefício
2. ✓ 4★ `0.883` 🔑 Custo beneficio excelente.
3. ✓ 5★ `0.870` 🔑 Excelente custo beneficio
4. ✓ 5★ `0.872` 🔑 Ótimo custo benefício
5. ✓ 5★ `0.865` 🔑 Ótimo custo beneficio.
6. ✓ 4★ `0.867` 🔑 vale o custo benefício
7. ✓ 5★ `0.860` 🔑 Ótimo custo-benefício
8. ✗ 4★ `0.859` 🔑 Bom custo - beneficio.
9. ✓ 3★ `0.859` 🔑 Bom custo benefício.
10. ✓ 5★ `0.865` 🔑 Ótimo preço eproduto
