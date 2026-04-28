import request from '@/utils/request'

export function uploadFile(file, type = 'default') {
  const formData = new FormData()
  formData.append('file', file)
  
  let url = '/files/upload'
  switch (type) {
    case 'avatar':
      url = '/files/upload/avatar'
      break
    case 'portfolio':
      url = '/files/upload/portfolio'
      break
    case 'requirement':
      url = '/files/upload/requirement'
      break
    case 'submission':
      url = '/files/upload/submission'
      break
  }
  
  return request({
    url,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadFiles(files, type = 'default') {
  const promises = files.map(file => uploadFile(file, type))
  return Promise.all(promises)
}
