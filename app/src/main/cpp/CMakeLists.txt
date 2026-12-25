cmake_minimum_required(VERSION 3.22.1)
project("ledgerengine")

add_library(ledgerengine SHARED ledger_engine.cpp)
find_library(log-lib log)
target_link_libraries(ledgerengine ${log-lib})
