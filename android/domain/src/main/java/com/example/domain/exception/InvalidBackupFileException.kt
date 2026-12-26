package com.example.domain.exception

// 동기화할 파일이 우리 앱의 백업 파일이 아니거나 손상된 경우. message는 사용자에게 그대로 보여준다.
class InvalidBackupFileException(message: String) : IllegalArgumentException(message)
