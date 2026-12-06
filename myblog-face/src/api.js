async function getJson(url){
    const res = await fetch(url)
    const body = await res.json()
    if(body.code !== 0){
        throw new Error(body.message || 'request failed')
    }
    return body.data
}

export async function fetchArticles(){
    return getJson('http://localhost:8080/articles')
}
export async function fetchArticle(id){
    return getJson(`http://localhost:8080/articles/${id}`)
}