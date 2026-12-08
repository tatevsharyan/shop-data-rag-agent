# Review search evaluation

Run on 2026-12-09 · 21 queries · top 10 results each · 42120 reviews indexed · ~25 ms per query

| Metric | Score |
|---|---|
| **Precision@10** (keyword-labelled) | **59%** |
| Precision@5 | 64% |
| Star agreement@10 (16 complaint/praise queries) | 88% |

Relevance labels are Portuguese keyword patterns (see `cases.json`), so they are approximate: a result marked ✗ can be a real miss or a synonym the pattern doesn't cover. Every ✗ is listed below.

| Case | Query | P@10 | P@5 | Stars |
|---|---|---|---|---|
| invoice | I did not receive the invoice | 10% | 20% | – |
| packaging | well packaged, arrived safely | 20% | 20% | 100% |
| split_delivery | my items came in separate deliveries | 20% | 40% | – |
| no_reply | the seller never answered my messages | 30% | 20% | 90% |
| size | the clothing size was wrong, too small | 30% | 20% | – |
| never_again | I will never buy from this store again | 30% | 20% | 100% |
| tracking | the tracking information was never updated | 40% | 40% | – |
| not_received | I never received my order | 50% | 40% | 90% |
| missing_items | only part of my order arrived, some items were missing | 50% | 60% | 80% |
| broken | product arrived broken | 60% | 80% | 80% |
| wrong_item | received a different product than I ordered | 60% | 80% | 90% |
| early | arrived much earlier than expected | 60% | 60% | 90% |
| fake | the product is fake, not original | 60% | 60% | 60% |
| defective | the product does not work | 70% | 100% | 90% |
| good_value | good value for the money | 70% | 80% | 90% |
| poor_quality | poor quality, cheap material | 80% | 100% | 80% |
| late | delivery was very late | 100% | 100% | 70% |
| good_quality | excellent product quality | 100% | 100% | 100% |
| not_as_pictured | the product looks different from the photo on the website | 100% | 100% | – |
| refund | I want my money back | 100% | 100% | 90% |
| recommend | I recommend this store | 100% | 100% | 100% |

## Per case

### broken: "product arrived broken" (P@10 60%)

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

### late: "delivery was very late" (P@10 100%)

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

### not_received: "I never received my order" (P@10 50%)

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

### wrong_item: "received a different product than I ordered" (P@10 60%)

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

### missing_items: "only part of my order arrived, some items were missing" (P@10 50%)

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

### early: "arrived much earlier than expected" (P@10 60%)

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

### good_quality: "excellent product quality" (P@10 100%)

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

### poor_quality: "poor quality, cheap material" (P@10 80%)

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

### not_as_pictured: "the product looks different from the photo on the website" (P@10 100%)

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

### no_reply: "the seller never answered my messages" (P@10 30%)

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

### refund: "I want my money back" (P@10 100%)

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

### size: "the clothing size was wrong, too small" (P@10 30%)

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

### fake: "the product is fake, not original" (P@10 60%)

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

### packaging: "well packaged, arrived safely" (P@10 20%)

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

### recommend: "I recommend this store" (P@10 100%)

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

### never_again: "I will never buy from this store again" (P@10 30%)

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

### defective: "the product does not work" (P@10 70%)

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

### tracking: "the tracking information was never updated" (P@10 40%)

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

### invoice: "I did not receive the invoice" (P@10 10%)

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

### split_delivery: "my items came in separate deliveries" (P@10 20%)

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

### good_value: "good value for the money" (P@10 70%)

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
