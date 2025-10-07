cmake_minimum_required(VERSION 3.22.1)
project(edgelib)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(edgelib SHARED native-lib.cpp)

find_package(OpenCV REQUIRED core imgproc)

target_include_directories(edgelib PRIVATE ${OpenCV_INCLUDE_DIRS})
target_link_libraries(
    edgelib
    ${OpenCV_LIBS}
    log
)

