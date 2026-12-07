cmake_minimum_required(VERSION 3.22.1)
project(dream_sd LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(SD_CPP_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/stable-diffusion.cpp")
if(NOT EXISTS "${SD_CPP_DIR}/CMakeLists.txt")
    message(FATAL_ERROR "stable-diffusion.cpp not found at ${SD_CPP_DIR}. Run git clone in CI.")
endif()

set(SD_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(SD_BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(SD_BUILD_SHARED_GGML_LIB OFF CACHE BOOL "" FORCE)
set(SD_BUILD_PCH OFF CACHE BOOL "" FORCE)
set(SD_WEBP OFF CACHE BOOL "" FORCE)
set(SD_WEBM OFF CACHE BOOL "" FORCE)
set(SD_OPENSSL OFF CACHE BOOL "" FORCE)
set(SD_CUDA OFF CACHE BOOL "" FORCE)
set(SD_VULKAN OFF CACHE BOOL "" FORCE)
set(SD_OPENCL OFF CACHE BOOL "" FORCE)
set(SD_METAL OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)

add_subdirectory("${SD_CPP_DIR}" "${CMAKE_CURRENT_BINARY_DIR}/sd_cpp_build")

add_library(dream_sd SHARED
    sd_jni.cpp
)

target_include_directories(dream_sd PRIVATE
    "${SD_CPP_DIR}/include"
)

find_library(log-lib log)

target_link_libraries(dream_sd PRIVATE
    stable-diffusion
    ${log-lib}
)

target_compile_options(dream_sd PRIVATE -O3 -fvisibility=hidden)
