async function deleteResource(contextPath, resourceType, id) {
    let requestParams = {
        method: 'DELETE'
    }
    await fetch(contextPath + '/' + resourceType + '?id=' + id, requestParams)
    location.reload()
}