cmake_minimum_required(VERSION 3.22.1)
project(dream_sd LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(SD_CPP_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/stable-diffusion.cpp")
if(NOT EXISTS "${SD_CPP_DIR}/CMakeLists.txt")
    message(FATAL_ERROR "stable-diffusion.cpp not found at ${SD_CPP_DIR}. Run git clone in CI.")
endif()

# Locate host glslc for Android Vulkan shader compilation (NDK shader-tools first, then system PATH)
if(NOT Vulkan_GLSLC_EXECUTABLE)
    find_program(HOST_GLSLC
        NAMES glslc
        PATHS
            "${CMAKE_ANDROID_NDK}/shader-tools/linux-x86_64"
            "${CMAKE_ANDROID_NDK}/shader-tools/darwin-x86_64"
            "/usr/bin"
            "/usr/local/bin"
        NO_CMAKE_FIND_ROOT_PATH
    )
    if(HOST_GLSLC)
        set(Vulkan_GLSLC_EXECUTABLE "${HOST_GLSLC}" CACHE FILEPATH "Host glslc compiler" FORCE)
        message(STATUS "DreamDiffusion: Using host glslc at ${Vulkan_GLSLC_EXECUTABLE}")
    endif()
endif()

set(SD_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(SD_BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(SD_BUILD_SHARED_GGML_LIB OFF CACHE BOOL "" FORCE)
set(SD_BUILD_PCH OFF CACHE BOOL "" FORCE)
set(SD_WEBP OFF CACHE BOOL "" FORCE)
set(SD_WEBM OFF CACHE BOOL "" FORCE)
set(SD_OPENSSL OFF CACHE BOOL "" FORCE)
set(SD_CUDA OFF CACHE BOOL "" FORCE)
set(SD_OPENCL OFF CACHE BOOL "" FORCE)
set(SD_METAL OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_CPU_ARM_ARCH "armv8.2-a+fp16+dotprod" CACHE STRING "" FORCE)

# Locate header-only SPIRV-Headers CMake package cleanly (works with Android NDK cross-compile root path)
set(LOCAL_SPIRV_PREFIX "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/spirv-install")
if(EXISTS "${LOCAL_SPIRV_PREFIX}/share/cmake/SPIRV-Headers/SPIRV-HeadersConfig.cmake")
    list(APPEND CMAKE_FIND_ROOT_PATH "${LOCAL_SPIRV_PREFIX}")
    set(SPIRV-Headers_DIR "${LOCAL_SPIRV_PREFIX}/share/cmake/SPIRV-Headers" CACHE PATH "" FORCE)
    include_directories(BEFORE SYSTEM "${LOCAL_SPIRV_PREFIX}/include")
    message(STATUS "DreamDiffusion: Using SPIRV-Headers at ${SPIRV-Headers_DIR}")
else()
    find_path(HOST_SPIRV_CMAKE_DIR
        NAMES SPIRV-HeadersConfig.cmake spirv-headers-config.cmake
        PATHS
            "/usr/share/cmake/SPIRV-Headers"
            "/usr/lib/x86_64-linux-gnu/cmake/SPIRV-Headers"
            "/usr/local/share/cmake/SPIRV-Headers"
        NO_CMAKE_FIND_ROOT_PATH
    )
    if(HOST_SPIRV_CMAKE_DIR)
        set(SPIRV-Headers_DIR "${HOST_SPIRV_CMAKE_DIR}" CACHE PATH "" FORCE)
        set(CMAKE_FIND_ROOT_PATH_MODE_PACKAGE BOTH)
        message(STATUS "DreamDiffusion: Using host SPIRV-Headers at ${SPIRV-Headers_DIR}")
    endif()
endif()

# Provide version-matched Vulkan C + C++ (vulkan.hpp) headers cleanly without pulling host libc
set(LOCAL_VULKAN_INC "${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/vulkan-inc")
if(EXISTS "${LOCAL_VULKAN_INC}/vulkan/vulkan.hpp")
    set(Vulkan_INCLUDE_DIR "${LOCAL_VULKAN_INC}" CACHE PATH "" FORCE)
    include_directories(BEFORE SYSTEM "${LOCAL_VULKAN_INC}")
    message(STATUS "DreamDiffusion: Using Vulkan C++ headers at ${LOCAL_VULKAN_INC}")
endif()

if(Vulkan_GLSLC_EXECUTABLE)
    set(SD_VULKAN ON CACHE BOOL "" FORCE)
    set(GGML_VULKAN ON CACHE BOOL "" FORCE)
else()
    message(WARNING "DreamDiffusion: glslc not found, falling back to optimized ARMv8.2 CPU only")
    set(SD_VULKAN OFF CACHE BOOL "" FORCE)
    set(GGML_VULKAN OFF CACHE BOOL "" FORCE)
endif()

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

if(SD_VULKAN)
    find_library(vulkan-lib vulkan)
    if(vulkan-lib)
        target_link_libraries(dream_sd PRIVATE ${vulkan-lib})
    endif()
endif()

target_compile_options(dream_sd PRIVATE -O3 -fvisibility=hidden)
